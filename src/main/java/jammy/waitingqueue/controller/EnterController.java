package jammy.waitingqueue.controller;

import jammy.waitingqueue.service.QueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EnterController {

    private final QueueService queueService;

    @PostMapping("/enter/direct")
    public String simpleEnter() throws InterruptedException {
        Thread.sleep(200);
        return "enter";
    }

    // 대기열 입장
    @PostMapping("/enter/queued")
    public String queueEnter(@RequestParam("userId") String userId) throws InterruptedException {
        // 대기열 검증
        queueService.consumeActive(userId);
        Thread.sleep(200);
        return "enter";
    }
}

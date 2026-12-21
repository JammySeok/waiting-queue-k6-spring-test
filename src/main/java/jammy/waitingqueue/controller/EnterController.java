package jammy.waitingqueue.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EnterController {

    @PostMapping("/enter")
    public String enter() throws InterruptedException {
        // 대기열로 보호할 대상 API. 로직 처리 시간 200ms를 흉내 냄
        Thread.sleep(200);

        return "enter";
    }
}

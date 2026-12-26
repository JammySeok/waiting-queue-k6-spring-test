package jammy.waitingqueue.controller;

import jammy.waitingqueue.model.dto.QueueStatusRes;
import jammy.waitingqueue.service.QueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/queue")
public class QueueController {

    private final QueueService queueService;

    @PostMapping("/enter")
    public ResponseEntity<QueueStatusRes> enterQueue(@RequestParam("userId") String userId) {
        QueueStatusRes data = queueService.enterWaitQueue(userId);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/status")
    public ResponseEntity<QueueStatusRes> getQueueStatus(@RequestParam("userId") String userId) {
        QueueStatusRes data = queueService.getQueueStatus(userId);
        return ResponseEntity.ok(data);
    }
}

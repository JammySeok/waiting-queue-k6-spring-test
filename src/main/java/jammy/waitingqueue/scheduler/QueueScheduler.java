package jammy.waitingqueue.scheduler;

import jammy.waitingqueue.service.QueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class QueueScheduler {

    private final QueueService queueService;

    @Value("${queue.admit-count}")
    private long admitCount;

    @Scheduled(fixedDelayString = "${queue.admit-interval}")
    public void admit() {
        queueService.enterActiveQueue(admitCount);
    }
}

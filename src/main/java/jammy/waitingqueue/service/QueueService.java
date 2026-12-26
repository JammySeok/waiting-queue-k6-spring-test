package jammy.waitingqueue.service;

import jammy.waitingqueue.model.enums.QueueStatus;
import jammy.waitingqueue.model.dto.QueueStatusRes;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class QueueService {

    private final StringRedisTemplate redisTemplate;

    private static final String REDIS_WAIT_KEY = "queue:wait";
    private static final String REDIS_ACTIVE_KEY = "queue:active:";
    private static final Duration REDIS_ACTIVE_TTL = Duration.ofMinutes(2);

    public QueueStatusRes enterWaitQueue(String userId) {

        long enterDate = System.currentTimeMillis();
        redisTemplate.opsForZSet().add(REDIS_WAIT_KEY, userId, enterDate);

        return new QueueStatusRes(QueueStatus.WAITING.name(), getRank(userId));
    }

    public void enterActiveQueue(long range) {

        Set<String> users = redisTemplate.opsForZSet().range(REDIS_WAIT_KEY, 0, range - 1);
        if (users == null || users.isEmpty()) {
            return;
        }

        users.forEach(
                user -> redisTemplate.opsForValue().set(
                        REDIS_ACTIVE_KEY + user,
                        String.valueOf(System.currentTimeMillis()),
                        REDIS_ACTIVE_TTL
                ));

        redisTemplate.opsForZSet().remove(REDIS_WAIT_KEY, users.toArray());
    }

    public QueueStatusRes getQueueStatus(String userId) {

        // 입장권이 있으면 입장 허용
        if (Boolean.TRUE.equals(redisTemplate.hasKey(REDIS_ACTIVE_KEY + userId))) {
            return new QueueStatusRes(QueueStatus.ALLOWED.name(), null);
        }

        // 대기열에 있으면 순번 응답
        Long rank = getRank(userId);
        if (rank != null) {
            return new QueueStatusRes(QueueStatus.WAITING.name(), rank);
        }

        // 둘 다 없음 (등록 안 함, 입장권 만료, 이미 입장)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    public void consumeActive(String userId) {
        Boolean deleted = redisTemplate.delete(REDIS_ACTIVE_KEY + userId);
        if (!Boolean.TRUE.equals(deleted)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private Long getRank(String member) {
        Long rank = redisTemplate.opsForZSet().rank(REDIS_WAIT_KEY, member);
        return (rank == null) ? null : rank + 1;
    }
}

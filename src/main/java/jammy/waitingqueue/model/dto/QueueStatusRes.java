package jammy.waitingqueue.model.dto;

public record QueueStatusRes(
        String status,
        Long rank
) {}

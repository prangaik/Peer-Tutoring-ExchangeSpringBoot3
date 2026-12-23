package edu.sst.peertutoringexchange.dto.finalproject;

import java.time.Instant;
import jakarta.validation.constraints.NotNull;

public class FinalDtos {
    public record SlotRequest(@NotNull Instant startTime,@NotNull Instant endTime){}
    public record SlotResponse(Long id,Instant startTime,Instant endTime){}
    public record RequestCreate(@NotNull Long slotId,String topic){}
    public record RequestDecision(boolean accept){}
    public record RequestResponse(Long id,Long slotId,String topic,String status,String learnerEmail,String tutorEmail){}
    public record NotificationResponse(Long id,String message,boolean read){}
}

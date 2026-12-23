package edu.sst.peertutoringexchange;

import edu.sst.peertutoringexchange.entity.*;
import edu.sst.peertutoringexchange.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class SlotConflictIntegrationTest {
    @Autowired AccountRepository accounts;
    @Autowired TimeSlotRepository slots;
    @Autowired SessionRequestRepository requests;
    @Autowired ConfirmedSessionRepository confirmed;

    @Test
    @Transactional
    void onlyOneConfirmedSessionCanOwnASlot() {
        Account tutor=accounts.save(new Account("conflict-tutor@example.test","x",Account.Role.TUTOR));
        Account learner1=accounts.save(new Account("conflict-learner1@example.test","x",Account.Role.LEARNER));
        Account learner2=accounts.save(new Account("conflict-learner2@example.test","x",Account.Role.LEARNER));
        TimeSlot slot=new TimeSlot();slot.setTutor(tutor);slot.setStartTime(Instant.now().plusSeconds(86400));slot.setEndTime(Instant.now().plusSeconds(90000));slot=slots.save(slot);
        TimeSlot savedSlot=slot;
        SessionRequest first=new SessionRequest();first.setLearner(learner1);first.setSlot(slot);first.setStatus(SessionRequest.Status.CONFIRMED);first=requests.save(first);
        confirmed.saveAndFlush(new ConfirmedSession(savedSlot,first));
        SessionRequest second=new SessionRequest();second.setLearner(learner2);second.setSlot(slot);second.setStatus(SessionRequest.Status.CONFIRMED);second=requests.save(second);
        SessionRequest savedSecond=second;

        assertThrows(DataIntegrityViolationException.class,
                () -> confirmed.saveAndFlush(new ConfirmedSession(savedSlot,savedSecond)));
    }
}

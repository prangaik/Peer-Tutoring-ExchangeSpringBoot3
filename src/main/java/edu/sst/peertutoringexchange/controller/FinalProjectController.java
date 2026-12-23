package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.finalproject.FinalDtos.*;
import edu.sst.peertutoringexchange.entity.*;
import edu.sst.peertutoringexchange.repository.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/final")
public class FinalProjectController {
    private final AccountRepository accounts; private final TutorProfileRepository profiles;
    private final TimeSlotRepository slots; private final SessionRequestRepository requests;
    private final ConfirmedSessionRepository confirmed; private final NotificationRepository notifications;
    private final SubjectRepository subjects;

    public FinalProjectController(AccountRepository accounts,TutorProfileRepository profiles,TimeSlotRepository slots,SessionRequestRepository requests,ConfirmedSessionRepository confirmed,NotificationRepository notifications,SubjectRepository subjects){
        this.accounts=accounts;this.profiles=profiles;this.slots=slots;this.requests=requests;this.confirmed=confirmed;this.notifications=notifications;this.subjects=subjects;
    }

    private Account current(HttpServletRequest http) {
        Object id=http.getAttribute("accountId");
        if(id==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"authentication required");
        return accounts.findById((Long)id).orElseThrow();
    }
    private void tutor(Account account){if(account.getRole()!=Account.Role.TUTOR) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"tutor role required");}
    private void learner(Account account){if(account.getRole()!=Account.Role.LEARNER) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"learner role required");}

    @GetMapping("/tutors")
    public List<?> tutors(@RequestParam(required=false) String subject){
        if(subject==null||subject.isBlank()) return profiles.findAll().stream().filter(p->p.getAccount()!=null).toList();
        return profiles.findDistinctByTag(subject).stream().filter(p->p.getAccount()!=null).toList();
    }

    @PostMapping("/slots")
    @ResponseStatus(HttpStatus.CREATED)
    public SlotResponse createSlot(@Valid @RequestBody SlotRequest request,HttpServletRequest http){
        Account tutor=current(http); tutor(tutor);
        if(request.startTime()==null||request.endTime()==null||!request.startTime().isBefore(request.endTime())||request.startTime().isBefore(Instant.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"invalid slot times");
        if(!slots.overlapping(tutor.getId(),request.startTime(),request.endTime()).isEmpty())
            throw new ResponseStatusException(HttpStatus.CONFLICT,"slot overlaps tutor availability");
        TimeSlot slot=new TimeSlot(); slot.setTutor(tutor);slot.setStartTime(request.startTime());slot.setEndTime(request.endTime());
        slot=slots.save(slot);return new SlotResponse(slot.getId(),slot.getStartTime(),slot.getEndTime());
    }

    @GetMapping("/tutors/{tutorId}/slots")
    public List<SlotResponse> tutorSlots(@PathVariable Long tutorId){
        var confirmedSlotIds=confirmed.findAll().stream().map(c->c.getSlot().getId()).collect(java.util.stream.Collectors.toSet());
        return slots.findByTutorId(tutorId).stream()
                .filter(s->s.getStartTime().isAfter(Instant.now())&&!confirmedSlotIds.contains(s.getId()))
                .map(s->new SlotResponse(s.getId(),s.getStartTime(),s.getEndTime())).toList();
    }

    @PostMapping("/subjects/{name}")
    @Transactional
    public String publishSubject(@PathVariable String name,HttpServletRequest http){
        Account tutor=current(http);tutor(tutor);
        if(name==null||name.trim().isEmpty()||name.trim().length()>40)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"invalid subject");
        TutorProfile profile=profiles.findByAccountId(tutor.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"tutor profile not found"));
        Subject subject=subjects.findByNameIgnoreCase(name.trim()).orElseGet(()->subjects.save(new Subject(name.trim())));
        profile.getSubjects().add(subject);
        if(!profile.getSubjectTags().stream().anyMatch(t->t.equalsIgnoreCase(name.trim()))) profile.getSubjectTags().add(name.trim());
        profiles.save(profile);
        return subject.getName();
    }

    @PostMapping("/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public RequestResponse createRequest(@Valid @RequestBody RequestCreate request,HttpServletRequest http){
        Account learner=current(http);learner(learner);
        TimeSlot slot=slots.findById(request.slotId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"slot not found"));
        if(!slot.getStartTime().isAfter(Instant.now())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"slot must be future");
        SessionRequest sr=new SessionRequest();sr.setLearner(learner);sr.setSlot(slot);sr.setTopic(request.topic());sr=requests.save(sr);
        return toResponse(sr);
    }

    @PostMapping("/requests/{id}/decision")
    @Transactional
    public RequestResponse decide(@PathVariable Long id,@Valid @RequestBody RequestDecision decision,HttpServletRequest http){
        Account tutor=current(http);tutor(tutor);
        SessionRequest sr=requests.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"request not found"));
        if(!sr.getSlot().getTutor().getId().equals(tutor.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"not the owning tutor");
        if(sr.getStatus()!=SessionRequest.Status.PENDING) throw new ResponseStatusException(HttpStatus.CONFLICT,"request is no longer pending");
        if(!decision.accept()){sr.setStatus(SessionRequest.Status.DECLINED);notifications.save(new Notification(sr.getLearner(),"Your request was declined"));return toResponse(requests.save(sr));}
        accounts.findByIdForUpdate(sr.getLearner().getId()).orElseThrow();
        if(!confirmed.findAll().stream().noneMatch(c->c.getRequest().getLearner().getId().equals(sr.getLearner().getId()) &&
                c.getSlot().getStartTime().isBefore(sr.getSlot().getEndTime()) && c.getSlot().getEndTime().isAfter(sr.getSlot().getStartTime())))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"learner has overlapping confirmed session");
        sr.setStatus(SessionRequest.Status.CONFIRMED);
        requests.save(sr);
        try { confirmed.saveAndFlush(new ConfirmedSession(sr.getSlot(),sr)); }
        catch(DataIntegrityViolationException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"slot already confirmed");}
        notifications.save(new Notification(sr.getLearner(),"Your request was confirmed"));
        return toResponse(sr);
    }

    @PostMapping("/requests/{id}/cancel")
    @Transactional
    public RequestResponse cancel(@PathVariable Long id,HttpServletRequest http){
        Account current=current(http);
        SessionRequest sr=requests.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"request not found"));
        boolean participant=current.getId().equals(sr.getLearner().getId())||current.getId().equals(sr.getSlot().getTutor().getId());
        if(!participant) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"not a participant");
        if(sr.getStatus()==SessionRequest.Status.CONFIRMED||sr.getStatus()==SessionRequest.Status.PENDING) {
            if(sr.getSlot().getStartTime().isBefore(Instant.now())) throw new ResponseStatusException(HttpStatus.CONFLICT,"session already started");
            sr.setStatus(SessionRequest.Status.CANCELLED);
            confirmed.findAll().stream().filter(c->c.getRequest().getId().equals(sr.getId())).findFirst().ifPresent(confirmed::delete);
            notifications.save(new Notification(sr.getLearner(),"Session cancelled"));
        } else throw new ResponseStatusException(HttpStatus.CONFLICT,"cannot cancel");
        return toResponse(requests.save(sr));
    }

    @PostMapping("/requests/{id}/complete")
    @Transactional
    public RequestResponse complete(@PathVariable Long id,HttpServletRequest http){
        Account tutor=current(http);tutor(tutor);
        SessionRequest sr=requests.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"request not found"));
        if(!sr.getSlot().getTutor().getId().equals(tutor.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"not the owning tutor");
        if(sr.getStatus()!=SessionRequest.Status.CONFIRMED) throw new ResponseStatusException(HttpStatus.CONFLICT,"session is not confirmed");
        sr.setStatus(SessionRequest.Status.COMPLETED);return toResponse(requests.save(sr));
    }

    @GetMapping("/history")
    public List<RequestResponse> history(HttpServletRequest http){
        Account current=current(http);
        if(current.getRole()==Account.Role.LEARNER) return requests.findByLearnerId(current.getId()).stream().map(this::toResponse).toList();
        return slots.findByTutorId(current.getId()).stream().flatMap(s->requests.findBySlotId(s.getId()).stream()).map(this::toResponse).toList();
    }

    @GetMapping("/notifications")
    public List<NotificationResponse> notifications(HttpServletRequest http){
        Account current=current(http);
        return notifications.findByRecipientIdOrderByCreatedAtDesc(current.getId()).stream().map(n->new NotificationResponse(n.getId(),n.getMessage(),n.isReadFlag())).toList();
    }

    private RequestResponse toResponse(SessionRequest sr){
        return new RequestResponse(sr.getId(),sr.getSlot().getId(),sr.getTopic(),sr.getStatus().name(),sr.getLearner().getEmail(),sr.getSlot().getTutor().getEmail());
    }
}

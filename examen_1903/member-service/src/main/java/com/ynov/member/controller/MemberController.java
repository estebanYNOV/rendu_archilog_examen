package com.ynov.member.controller;

import com.ynov.member.model.Member;
import com.ynov.member.model.SubscriptionType;
import com.ynov.member.repository.MemberRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/members")
public class MemberController {
    private final MemberRepository memberRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public MemberController(MemberRepository memberRepository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.memberRepository = memberRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @GetMapping
    public List<Member> all() {
        return memberRepository.findAll();
    }

    @PostMapping
    public Member create(@RequestBody Member member) {
        if (member.getSubscriptionType() == null) member.setSubscriptionType(SubscriptionType.BASIC);
        if (member.getMaxConcurrentBookings() == null) {
            switch (member.getSubscriptionType()) {
                case BASIC:
                    member.setMaxConcurrentBookings(2);
                    break;
                case PRO:
                    member.setMaxConcurrentBookings(5);
                    break;
                case ENTERPRISE:
                    member.setMaxConcurrentBookings(10);
                    break;
            }
        }
        return memberRepository.save(member);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Member> get(@PathVariable Long id) {
        Optional<Member> m = memberRepository.findById(id);
        return m.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Member> update(@PathVariable Long id, @RequestBody Member updated) {
        return memberRepository.findById(id).map(m -> {
            m.setFullName(updated.getFullName());
            m.setEmail(updated.getEmail());
            m.setSubscriptionType(updated.getSubscriptionType());
            m.setSuspended(updated.isSuspended());
            m.setMaxConcurrentBookings(updated.getMaxConcurrentBookings());
            memberRepository.save(m);
            return ResponseEntity.ok(m);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!memberRepository.existsById(id)) return ResponseEntity.notFound().build();
        Map<String, Object> event = Map.of("type", "MEMBER_DELETED", "memberId", id);
        kafkaTemplate.send("member-events", event);
        memberRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @KafkaListener(topics = "member-events", groupId = "member-service-group")
    public void handle(Map<String, Object> event) {
        if (event == null || event.get("type") == null) return;
        String type = event.get("type").toString();
        if ("SUSPEND_MEMBER".equals(type) || "UNSUSPEND_MEMBER".equals(type)) {
            Long memberId = ((Number) event.get("memberId")).longValue();
            memberRepository.findById(memberId).ifPresent(m -> {
                m.setSuspended("SUSPEND_MEMBER".equals(type));
                memberRepository.save(m);
            });
        }
    }
}

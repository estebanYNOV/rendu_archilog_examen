package com.ynov.member.controller;

import com.ynov.member.model.Member;
import com.ynov.member.model.SubscriptionType;
import com.ynov.member.repository.MemberRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/members")
public class MemberController {
    private final MemberRepository memberRepository;

    public MemberController(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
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
        memberRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}


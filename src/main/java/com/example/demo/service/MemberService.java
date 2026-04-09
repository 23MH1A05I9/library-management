package com.example.demo.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.demo.model.Member;
import com.example.demo.repository.MemberRepository;

@Service
public class MemberService {

    @Autowired
    private MemberRepository memberRepository;

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public Member addMember(Member member) {
        return memberRepository.save(member);
    }

    public Member updateMember(String id, Member updated) {
        Optional<Member> opt = memberRepository.findById(id);
        if (opt.isPresent()) {
            Member m = opt.get();
            m.setMemberId(updated.getMemberId());
            m.setName(updated.getName());
            m.setEmail(updated.getEmail());
            m.setPhone(updated.getPhone());
            m.setJoinDate(updated.getJoinDate());
            return memberRepository.save(m);
        }
        return null;
    }

    public void deleteMember(String id) {
        memberRepository.deleteById(id);
    }

    public long countMembers() {
        return memberRepository.count();
    }
}
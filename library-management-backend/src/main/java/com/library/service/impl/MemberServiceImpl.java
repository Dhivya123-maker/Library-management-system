package com.library.service.impl;

import com.library.dto.request.MemberRequest;
import com.library.dto.response.MemberResponse;
import com.library.entity.Member;
import com.library.entity.MemberStatus;
import com.library.exception.BusinessException;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.MemberMapper;
import com.library.repository.MemberRepository;
import com.library.repository.TransactionRepository;
import com.library.service.MemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.library.entity.TransactionStatus.ISSUED;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final TransactionRepository transactionRepository;
    private final MemberMapper memberMapper;

    @Override
    @Transactional
    public MemberResponse createMember(MemberRequest request) {
        log.debug("Creating member with email: {}", request.getEmail());

        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Member", "email", request.getEmail());
        }

        Member member = memberMapper.toEntity(request);
        Member saved = memberRepository.save(member);
        log.info("Created member id={}", saved.getId());
        return memberMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public MemberResponse updateMember(Long id, MemberRequest request) {
        log.debug("Updating member id={}", id);

        Member member = findMemberById(id);

        if (memberRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new DuplicateResourceException("Member", "email", request.getEmail());
        }

        memberMapper.updateEntity(member, request);
        Member saved = memberRepository.save(member);
        log.info("Updated member id={}", saved.getId());
        return memberMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public MemberResponse deactivateMember(Long id) {
        log.debug("Deactivating member id={}", id);

        Member member = findMemberById(id);

        long activeIssues = transactionRepository.countByMemberIdAndStatus(id, ISSUED);
        if (activeIssues > 0) {
            throw new BusinessException(
                    "Cannot deactivate member with " + activeIssues + " active book issue(s). Please return all books first.");
        }

        member.setStatus(MemberStatus.INACTIVE);
        Member saved = memberRepository.save(member);
        log.info("Deactivated member id={}", saved.getId());
        return memberMapper.toResponse(saved);
    }

    @Override
    public MemberResponse getMemberById(Long id) {
        return memberMapper.toResponse(findMemberById(id));
    }

    @Override
    public Page<MemberResponse> searchMembers(String search, MemberStatus status, Pageable pageable) {
        return memberRepository.searchMembers(search, status, pageable)
                .map(memberMapper::toResponse);
    }

    // ---------------------------------------------------------------
    // Private helpers
    // ---------------------------------------------------------------

    private Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member", id));
    }
}

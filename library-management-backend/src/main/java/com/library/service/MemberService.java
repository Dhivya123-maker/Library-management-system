package com.library.service;

import com.library.dto.request.MemberRequest;
import com.library.dto.response.MemberResponse;
import com.library.entity.MemberStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MemberService {

    MemberResponse createMember(MemberRequest request);

    MemberResponse updateMember(Long id, MemberRequest request);

    MemberResponse deactivateMember(Long id);

    MemberResponse getMemberById(Long id);

    Page<MemberResponse> searchMembers(String search, MemberStatus status, Pageable pageable);
}

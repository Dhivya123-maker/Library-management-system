package com.library.mapper;

import com.library.dto.request.MemberRequest;
import com.library.dto.response.MemberResponse;
import com.library.entity.Member;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MemberMapper {

    MemberResponse toResponse(Member member);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "transactions", ignore = true)
    Member toEntity(MemberRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "transactions", ignore = true)
    void updateEntity(@MappingTarget Member member, MemberRequest request);
}

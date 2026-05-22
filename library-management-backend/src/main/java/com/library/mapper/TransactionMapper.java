package com.library.mapper;

import com.library.dto.response.TransactionResponse;
import com.library.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransactionMapper {

    @Mapping(source = "book.id",    target = "bookId")
    @Mapping(source = "book.title", target = "bookTitle")
    @Mapping(source = "book.isbn",  target = "bookIsbn")
    @Mapping(source = "member.id",       target = "memberId")
    @Mapping(source = "member.name",     target = "memberName")
    @Mapping(source = "member.email",    target = "memberEmail")
    TransactionResponse toResponse(Transaction transaction);
}

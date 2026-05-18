package com.example.tutorial.model.pageable;

import java.util.List;

import com.example.tutorial.dto.transactions.TransactionResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class PageableTransaction {
    private List<TransactionResponse> transactions;
    private int pageNo;
    private int pageSize;
    private Long totalElements;
    private int totalPages;
    private boolean last;
}

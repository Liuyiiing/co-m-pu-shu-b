package com.campushub.backend.mapper;

import com.campushub.backend.domain.CompletionProof;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CompletionProofRepository {

    int insertBatch(@Param("proofs") List<CompletionProof> proofs);

    List<CompletionProof> findByOrderId(@Param("orderId") Long orderId);
}

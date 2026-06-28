package com.campushub.backend.mapper;

import com.campushub.backend.dto.AdminReportQuery;
import com.campushub.backend.domain.Report;
import com.campushub.backend.vo.AdminReportSummaryResponse;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReportRepository {

    int insert(Report report);

    Report findById(@Param("id") Long id);

    List<AdminReportSummaryResponse> findAdminReportPage(@Param("query") AdminReportQuery query);

    long countAdminReportPage(@Param("query") AdminReportQuery query);

    int update(Report report);
}

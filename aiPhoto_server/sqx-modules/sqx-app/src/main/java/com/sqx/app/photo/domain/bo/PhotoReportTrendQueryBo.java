package com.sqx.app.photo.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 业务报表趋势查询入参
 */
@Data
@Schema(description = "业务报表趋势查询入参")
public class PhotoReportTrendQueryBo {

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "开始日期，默认近7天")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "结束日期，默认今天")
    private LocalDate endDate;
}

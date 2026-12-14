package com.sqx.app.photo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.photo.domain.bo.*;
import com.sqx.app.photo.domain.vo.RepairRecordVo;
import com.sqx.app.photo.domain.vo.RepairTaskVo;
import com.sqx.app.photo.domain.vo.SaveOriginVo;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 修复业务服务
 */
public interface PhotoRepairService {

    RepairTaskVo createTask(Long userId, CreateRepairTaskBo bo);

    RepairTaskVo getTaskStatus(Long userId, Long taskId);

    IPage<RepairRecordVo> recordPage(Long userId, RepairRecordPageBo bo);

    RepairRecordVo recordInfo(Long userId, Long recordId);

    void streamResultImage(Long recordId, HttpServletResponse response) throws IOException;

    SaveOriginVo saveOrigin(Long userId, Long recordId);

    void persistClientResult(Long userId, RepairPersistResultBo bo);

    void retryTask(Long taskId);
}

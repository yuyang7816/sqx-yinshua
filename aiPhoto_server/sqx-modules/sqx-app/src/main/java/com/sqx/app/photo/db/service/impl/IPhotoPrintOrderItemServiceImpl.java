package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoPrintOrderItemMapper;
import com.sqx.app.photo.db.service.IPhotoPrintOrderItemService;
import com.sqx.app.photo.domain.entity.PhotoPrintOrderItem;
import org.springframework.stereotype.Service;

@Service
public class IPhotoPrintOrderItemServiceImpl extends ServiceImpl<PhotoPrintOrderItemMapper, PhotoPrintOrderItem>
        implements IPhotoPrintOrderItemService {
}

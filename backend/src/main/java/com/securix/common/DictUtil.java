package com.securix.common;

import com.securix.entity.DictItem;
import com.securix.mapper.DictItemMapper;
import org.springframework.stereotype.Component;

@Component
public class DictUtil {

    private final DictItemMapper dictItemMapper;

    public DictUtil(DictItemMapper dictItemMapper) {
        this.dictItemMapper = dictItemMapper;
    }

    public String getDictName(String dictId, String itemCode) {
        DictItem item = dictItemMapper.selectByKeys(dictId, itemCode);
        return item != null ? item.getItemName() : itemCode;
    }
}

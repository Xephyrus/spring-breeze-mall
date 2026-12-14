package cn.breeze.modules.permission.serviceimpl;

import cn.breeze.common.utils.Ids;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.permission.entity.dos.SystemLog;
import cn.breeze.modules.permission.entity.vo.SystemLogVO;
import cn.breeze.modules.permission.mapper.SystemLogMapper;
import cn.breeze.modules.permission.service.SystemLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 系统日志（MySQL）
 */
@Service
@RequiredArgsConstructor
public class SystemLogServiceImpl implements SystemLogService {

    private final SystemLogMapper systemLogMapper;

    @Override
    public void saveLog(SystemLogVO systemLogVO) {
        if (systemLogVO == null) {
            return;
        }
        SystemLog entity = systemLogVO.toEntity();
        if (Strings.isEmpty(entity.getId())) {
            entity.setId(Ids.getSnowflakeNextIdStr());
        }
        if (entity.getCreateTime() == null) {
            entity.setCreateTime(System.currentTimeMillis());
        }
        systemLogMapper.insert(entity);
    }

    @Override
    public void deleteLog(List<String> id) {
        if (id == null || id.isEmpty()) {
            return;
        }
        systemLogMapper.deleteByIds(id);
    }

    @Override
    public void flushAll() {
        systemLogMapper.delete(Wrappers.emptyWrapper());
    }

    @Override
    public IPage<SystemLogVO> queryLog(
            String storeId, String operatorName, String key, SearchVO searchVo, PageVO pageVO) {
        pageVO.setNotConvert(true);
        LambdaQueryWrapper<SystemLog> wrapper = Wrappers.lambdaQuery();
        if (Strings.isNotEmpty(storeId)) {
            wrapper.eq(SystemLog::getStoreId, Long.parseLong(storeId));
        }
        if (Strings.isNotEmpty(operatorName)) {
            wrapper.like(SystemLog::getUsername, operatorName);
        }
        if (Strings.isNotEmpty(key)) {
            wrapper.and(w -> w.like(SystemLog::getRequestUrl, key)
                    .or()
                    .like(SystemLog::getRequestParam, key)
                    .or()
                    .like(SystemLog::getResponseBody, key)
                    .or()
                    .like(SystemLog::getName, key)
                    .or()
                    .like(SystemLog::getCustomerLog, key)
                    .or()
                    .like(SystemLog::getIpInfo, key));
        }
        if (searchVo != null && searchVo.getConvertStartDate() != null && searchVo.getConvertEndDate() != null) {
            wrapper.between(
                    SystemLog::getCreateTime,
                    searchVo.getConvertStartDate().getTime(),
                    searchVo.getConvertEndDate().getTime());
        }
        if (Strings.isNotEmpty(pageVO.getSort()) && Strings.isNotEmpty(pageVO.getOrder())) {
            boolean asc = "asc".equalsIgnoreCase(pageVO.getOrder());
            switch (pageVO.getSort()) {
                case "createTime" -> wrapper.orderBy(true, asc, SystemLog::getCreateTime);
                case "costTime" -> wrapper.orderBy(true, asc, SystemLog::getCostTime);
                case "username" -> wrapper.orderBy(true, asc, SystemLog::getUsername);
                default -> wrapper.orderByDesc(SystemLog::getCreateTime);
            }
        } else {
            wrapper.orderByDesc(SystemLog::getCreateTime);
        }

        Page<SystemLog> page = new Page<>(pageVO.getPageNumber(), pageVO.getPageSize());
        IPage<SystemLog> result = systemLogMapper.selectPage(page, wrapper);
        Page<SystemLogVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(
                result.getRecords().stream().map(SystemLogVO::fromEntity).toList());
        return voPage;
    }
}

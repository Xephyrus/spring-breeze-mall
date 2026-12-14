package cn.breeze.modules.system.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.system.entity.dos.ServiceNotice;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 服务订阅消息业务层
 *
 * @author Chopper
 * @since 2020/11/17 8:02 下午
 */
public interface ServiceNoticeService {

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 记录，不存在时返回 null
     */
    ServiceNotice getById(String id);

    /**
     * 新增或更新。
     *
     * @param serviceNotice 记录
     * @return 是否成功
     */
    boolean saveOrUpdate(ServiceNotice serviceNotice);

    /**
     * 批量删除。
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeByIds(java.util.Collection<String> ids);

    /**
     * 服务订阅消息分页查询
     *
     * @param entity 查询参数
     * @param searchVO 查询条件
     * @param pageVO 分页参数
     * @return 分页结果
     */
    IPage<ServiceNotice> getByPage(ServiceNotice entity, SearchVO searchVO, PageVO pageVO);
}

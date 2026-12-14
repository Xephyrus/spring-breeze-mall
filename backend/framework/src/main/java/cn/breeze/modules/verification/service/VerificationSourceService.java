package cn.breeze.modules.verification.service;

import cn.breeze.cache.CachePrefix;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.verification.entity.dos.VerificationSource;
import cn.breeze.modules.verification.entity.dto.VerificationDTO;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 验证码资源维护 业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:44 下午
 */
public interface VerificationSourceService {

    /**
     * 按主键查询验证码资源。
     *
     * @param id 主键
     * @return 资源，不存在时返回 null
     */
    VerificationSource getById(String id);

    /**
     * 新增验证码资源。
     *
     * @param source 资源
     * @return 是否成功
     */
    boolean save(VerificationSource source);

    /**
     * 按主键更新验证码资源。
     *
     * @param source 资源
     * @return 是否成功
     */
    boolean updateById(VerificationSource source);

    /**
     * 按主键批量删除验证码资源。
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeByIds(java.util.Collection<String> ids);

    /**
     * 缓存
     */
    String VERIFICATION_CACHE = CachePrefix.VERIFICATION.getPrefix();

    /**
     * 初始化缓存
     *
     * @return
     */
    VerificationDTO initCache();

    /**
     * 获取验证缓存
     *
     * @return 验证码
     */
    VerificationDTO getVerificationCache();

    /**
     * 验证码资源分页查询
     *
     * @param entity 查询参数
     * @param searchVO 查询条件
     * @param pageVO 分页参数
     * @return 分页结果
     */
    IPage<VerificationSource> getByPage(VerificationSource entity, SearchVO searchVO, PageVO pageVO);
}

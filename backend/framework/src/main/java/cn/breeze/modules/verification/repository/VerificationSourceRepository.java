package cn.breeze.modules.verification.repository;

import cn.breeze.modules.system.mapper.VerificationSourceMapper;
import cn.breeze.modules.verification.entity.dos.VerificationSource;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 验证码资源数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@Repository
@RequiredArgsConstructor
public class VerificationSourceRepository {

    private final VerificationSourceMapper verificationSourceMapper;

    /**
     * 查询全部验证码资源（初始化拼图缓存用）。
     *
     * @return 资源列表
     */
    public List<VerificationSource> listAll() {
        return verificationSourceMapper.selectList(null);
    }

    /**
     * 验证码资源分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<VerificationSource> pageMatching(IPage<VerificationSource> page, Wrapper<VerificationSource> wrapper) {
        return verificationSourceMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键查询验证码资源。
     *
     * @param id 主键
     * @return 资源（不存在时为空）
     */
    public Optional<VerificationSource> findById(String id) {
        return Optional.ofNullable(verificationSourceMapper.selectById(id));
    }

    /**
     * 新增验证码资源。
     *
     * @param source 资源
     * @return 是否成功
     */
    public boolean insert(VerificationSource source) {
        return verificationSourceMapper.insert(source) > 0;
    }

    /**
     * 按主键更新验证码资源。
     *
     * @param source 资源
     * @return 是否成功
     */
    public boolean updateById(VerificationSource source) {
        return verificationSourceMapper.updateById(source) > 0;
    }

    /**
     * 按主键批量删除验证码资源。
     *
     * @param ids 主键集合
     * @return 是否删除了至少一行
     */
    public boolean removeByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return verificationSourceMapper.deleteByIds(ids) > 0;
    }
}

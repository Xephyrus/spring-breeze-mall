package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.dos.CategoryParameter;
import cn.breeze.modules.goods.entity.dos.Parameters;
import cn.breeze.modules.goods.entity.dto.GoodsParamsDTO;
import cn.breeze.modules.goods.entity.dto.GoodsParamsSearchDTO;
import cn.breeze.modules.goods.repository.ParametersRepository;
import cn.breeze.modules.goods.service.CategoryParameterService;
import cn.breeze.modules.goods.service.ParametersService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品参数定义及分类关联服务，不回写商品已保存的参数内容或发送商品索引消息。
 *
 * @author pikachu
 * @since 2020-03-02 16:18:56
 */
@Service
@RequiredArgsConstructor
public class ParametersServiceImpl implements ParametersService {

    private final CategoryParameterService categoryParameterService;

    private final ParametersRepository parametersRepository;

    @Override
    public boolean removeById(String id) {
        return parametersRepository.deleteById(id);
    }

    /**
     * 按参数名称模糊分页查询商品参数定义，并按创建时间倒序排列。
     *
     * @param goodsParamsSearchDTO 参数名称及分页条件
     * @return 商品参数分页结果
     */
    @Override
    public IPage<Parameters> parametersPage(GoodsParamsSearchDTO goodsParamsSearchDTO) {
        LambdaQueryWrapper<Parameters> queryWrapper = new LambdaQueryWrapper<>();
        if (Strings.isNotBlank(goodsParamsSearchDTO.getParamName())) {
            queryWrapper.like(Parameters::getParamName, goodsParamsSearchDTO.getParamName());
        }

        queryWrapper.orderByDesc(Parameters::getCreateTime);
        return parametersRepository.pageMatching(PageUtil.initPage(goodsParamsSearchDTO), goodsParamsSearchDTO);
    }

    /**
     * 保存商品参数定义后维护分类关联，返回参数记录的保存结果。
     *
     * @param goodsParamsDTO 商品参数定义及分类关联列表
     * @return 参数记录是否保存成功
     */
    @Override
    public boolean addParameter(GoodsParamsDTO goodsParamsDTO) {

        Parameters parameters = new Parameters();
        GoodsConvertMapper.INSTANCE.applyParams(goodsParamsDTO, parameters);
        Boolean isSave = parametersRepository.insert(parameters);
        List<String> categoryIds = new ArrayList<>();
        for (CategoryParameter categoryParameter : goodsParamsDTO.getCategoryParameterList()) {
            categoryIds.add(categoryParameter.getCategoryId());
        }
        categoryParameterService.saveCategoryParameterList(parameters.getId(), categoryIds);

        return isSave;
    }

    /**
     * 校验参数定义存在后更新其内容及分类关联，两类写入参与同一事务。
     * 保留商品已有参数内容，不触发历史商品回写或索引消息。
     *
     * @param goodsParamsDTO 参数信息
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateParameter(GoodsParamsDTO goodsParamsDTO) {
        Parameters origin =
                parametersRepository.findById(goodsParamsDTO.getId()).orElse(null);
        if (origin == null) {
            throw new ServiceException(ResultCode.CATEGORY_NOT_EXIST);
        }

        Boolean isUpdate = parametersRepository.updateById(GoodsConvertMapper.INSTANCE.toParameters(goodsParamsDTO));
        List<String> categoryIds = new ArrayList<>();
        for (CategoryParameter categoryParameter : goodsParamsDTO.getCategoryParameterList()) {
            categoryIds.add(categoryParameter.getCategoryId());
        }
        categoryParameterService.saveCategoryParameterList(goodsParamsDTO.getId(), categoryIds);
        return isUpdate;
    }

    /**
     * 读取商品参数定义及其当前关联的分类列表。
     *
     * @param id 商品参数定义主键
     * @return 参数定义及分类关联信息
     */
    @Override
    public GoodsParamsDTO getGoodsParamsDTO(String id) {

        GoodsParamsDTO goodsParamsDTO = new GoodsParamsDTO();
        Parameters parameters = parametersRepository.findById(id).orElse(null);
        GoodsConvertMapper.INSTANCE.toParamsDto(parameters, goodsParamsDTO);
        goodsParamsDTO.setCategoryParameterList(
                categoryParameterService.getCategoryParamListByParameterId(parameters.getId()));
        return goodsParamsDTO;
    }

    /**
     * 根据分类关联查询商品参数定义，无关联时直接返回空列表。
     *
     * @param categoryId 商品分类主键
     * @return 该分类关联的参数定义列表
     */
    @Override
    public List<Parameters> getParametersByCategoryId(String categoryId) {
        List<CategoryParameter> categoryParameterList = categoryParameterService.getCategoryParamList(categoryId);
        List<String> parametersId = new ArrayList<>();
        for (CategoryParameter categoryParameter : categoryParameterList) {
            parametersId.add(categoryParameter.getParameterId());
        }
        if (parametersId.isEmpty()) {
            return Collections.emptyList();
        }
        return parametersRepository.listByIds(parametersId);
    }
}

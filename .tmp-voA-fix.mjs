import fs from 'node:fs'
const base = 'backend/framework/src/main/java/cn/lili/modules'

// 1) GoodsConvertMapper 增加 VO→实体
const gm = `${base}/goods/convert/GoodsConvertMapper.java`
let g = fs.readFileSync(gm, 'utf8')
const add = `
    /**
     * 品牌视图 → 品牌实体。
     *
     * @param vo 品牌视图
     * @return 品牌实体
     */
    Brand toBrand(BrandVO vo);

    /**
     * 商品参数 DTO → 参数实体。
     *
     * @param dto 参数 DTO
     * @return 参数实体
     */
    Parameters toParameters(GoodsParamsDTO dto);

    /**
     * 商品 SKU DTO → SKU 实体。
     *
     * @param dto SKU DTO
     * @return SKU 实体
     */
    GoodsSku toGoodsSku(GoodsSkuDTO dto);

    /**
     * 商品 SKU 视图 → SKU 实体。
     *
     * @param vo SKU 视图
     * @return SKU 实体
     */
    GoodsSku toGoodsSkuFromVO(GoodsSkuVO vo);
`
const lines = g.split(/\r?\n/)
let last = -1
for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
g = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
for (const imp of ['cn.lili.modules.goods.entity.dos.Brand', 'cn.lili.modules.goods.entity.vos.BrandVO']) {
  if (!g.includes(`import ${imp};`)) g = g.replace(/^import /m, `import ${imp};\nimport `)
}
fs.writeFileSync(gm, g, 'utf8')
console.log('  ✓ GoodsConvertMapper')

// 2) 新建 SearchConvertMapper
fs.writeFileSync(`${base}/search/convert/SearchConvertMapper.java`, `package cn.lili.modules.search.convert;

import cn.lili.modules.search.entity.dos.CustomWords;
import cn.lili.modules.search.entity.vo.CustomWordsVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 搜索域转换。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SearchConvertMapper {

    /** 静态实例 */
    SearchConvertMapper INSTANCE = Mappers.getMapper(SearchConvertMapper.class);

    /**
     * 自定义词视图 → 实体。
     *
     * @param vo 自定义词视图
     * @return 实体
     */
    CustomWords toCustomWords(CustomWordsVO vo);
}
`, 'utf8')
console.log('  ✓ SearchConvertMapper')

// 3) 调用点
const patches = [
  ['backend/framework/src/main/java/cn/lili/modules/goods/serviceimpl/BrandServiceImpl.java', [
    ['return this.save(brandVO);', 'return this.save(GoodsConvertMapper.INSTANCE.toBrand(brandVO));'],
    ['return this.updateById(brandVO);', 'return this.updateById(GoodsConvertMapper.INSTANCE.toBrand(brandVO));'],
  ], 'cn.lili.modules.goods.convert.GoodsConvertMapper'],
  ['backend/framework/src/main/java/cn/lili/modules/goods/serviceimpl/ParametersServiceImpl.java', [
    ['Boolean isUpdate = this.updateById(goodsParamsDTO);', 'Boolean isUpdate = this.updateById(GoodsConvertMapper.INSTANCE.toParameters(goodsParamsDTO));'],
  ], 'cn.lili.modules.goods.convert.GoodsConvertMapper'],
  ['backend/framework/src/main/java/cn/lili/modules/search/serviceimpl/CustomWordsServiceImpl.java', [
    ['return this.save(customWordsVO);', 'return this.save(SearchConvertMapper.INSTANCE.toCustomWords(customWordsVO));'],
    ['return this.updateById(customWordsVO);', 'return this.updateById(SearchConvertMapper.INSTANCE.toCustomWords(customWordsVO));'],
  ], 'cn.lili.modules.search.convert.SearchConvertMapper'],
  ['backend/framework/src/main/java/cn/lili/modules/search/serviceimpl/GoodsSearchServiceImpl.java', [
    ['GoodsIndex index = new GoodsIndex(sku, params);', 'GoodsIndex index = new GoodsIndex(GoodsConvertMapper.INSTANCE.toGoodsSku(sku), params);'],
  ], 'cn.lili.modules.goods.convert.GoodsConvertMapper'],
  ['backend/framework/src/main/java/cn/lili/modules/goods/serviceimpl/CategoryServiceImpl.java', [
    ['categoryVOList.sort(Comparator.comparing(Category::getSortOrder));', 'categoryVOList.sort(Comparator.comparing(CategoryVO::getSortOrder));'],
  ], null],
]
for (const [file, pairs, imp] of patches) {
  let t = fs.readFileSync(file, 'utf8')
  let hit = 0
  for (const [from, to] of pairs) { if (t.includes(from)) { t = t.split(from).join(to); hit++ } }
  if (imp && !t.includes(`import ${imp};`)) t = t.replace(/^import /m, `import ${imp};\nimport `)
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + ' (' + hit + ')')
}

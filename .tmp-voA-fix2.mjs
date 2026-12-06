import fs from 'node:fs'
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
  if (imp && !t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + ' (' + hit + ')')
}

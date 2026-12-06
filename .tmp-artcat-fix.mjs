import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/other/ArticleCategoryManagerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('public ResultMessage<ArticleCategory> getArticleCategory(@PathVariable String id) {', 'public ResultMessage<ArticleCategoryVO> getArticleCategory(@PathVariable String id) {')
t = t.replace('return ResultUtil.data(this.articleCategoryService.getById(id));',
  'return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleCategoryVO(this.articleCategoryService.getById(id)));')
t = t.replace('public ResultMessage<ArticleCategory> save(@Valid ArticleCategory articleCategory) {', 'public ResultMessage<ArticleCategoryVO> save(@Valid ArticleCategory articleCategory) {')
t = t.replace('return ResultUtil.data(articleCategoryService.saveArticleCategory(articleCategory));',
  'return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleCategoryVO(\n                  articleCategoryService.saveArticleCategory(articleCategory)));')
t = t.replace('public ResultMessage<ArticleCategory> update(', 'public ResultMessage<ArticleCategoryVO> update(')
t = t.replace('return ResultUtil.data(articleCategoryService.updateArticleCategory(articleCategory));',
  'return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleCategoryVO(\n                  articleCategoryService.updateArticleCategory(articleCategory)));')
t = t.replace('public ResultMessage<ArticleCategory> deleteById(@PathVariable String id) {', 'public ResultMessage<Object> deleteById(@PathVariable String id) {')
if (!t.includes('import cn.lili.modules.page.convert.PageConvertMapper;')) {
  t = t.replace('import cn.lili.modules.page.service.ArticleCategoryService;', 'import cn.lili.modules.page.convert.PageConvertMapper;\nimport cn.lili.modules.page.service.ArticleCategoryService;')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ ArticleCategoryManagerController')

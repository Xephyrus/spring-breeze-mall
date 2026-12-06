import fs from 'node:fs'

// 1) ArticleVO 增加详情字段
const v = 'backend/framework/src/main/java/cn/lili/modules/page/entity/vos/ArticleVO.java'
let vt = fs.readFileSync(v, 'utf8')
if (!vt.includes('private String content;')) {
  vt = vt.replace(`    @Schema(description = "开启状态")
    private Boolean openStatus;
}`,
`    @Schema(description = "开启状态")
    private Boolean openStatus;

    @Schema(description = "分类ID")
    private String categoryId;

    @Schema(description = "文章内容")
    private String content;

    @Schema(description = "文章类型")
    private String type;

    @Schema(description = "创建时间")
    private java.util.Date createTime;
}`)
  fs.writeFileSync(v, vt, 'utf8')
  console.log('  ✓ ArticleVO 补字段')
}

// 2) mapper
const m = 'backend/framework/src/main/java/cn/lili/modules/page/convert/PageConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toArticleVO')) {
  const add = `
    /**
     * 文章实体 → 文章视图。
     *
     * @param article 文章实体
     * @return 文章视图
     */
    ArticleVO toArticleVO(Article article);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  if (!mt.includes('import cn.lili.modules.page.entity.vos.ArticleVO;')) mt = mt.replace(/^import /m, 'import cn.lili.modules.page.entity.vos.ArticleVO;\nimport ')
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

function patch(file, rules) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = 0
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss++; continue }
    t = t.split(from).join(to)
  }
  if (!t.includes('import cn.lili.modules.page.convert.PageConvertMapper;')) {
    t = t.replace('import cn.lili.modules.page.service.ArticleService;', 'import cn.lili.modules.page.convert.PageConvertMapper;\nimport cn.lili.modules.page.service.ArticleService;')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss ? '（未匹配 ' + miss + '）' : ''))
}

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/other/ArticleManagerController.java', [
  ['public ResultMessage<Article> get(@PathVariable String id) {', 'public ResultMessage<ArticleVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(articleService.getById(id));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(articleService.getById(id)));'],
  ['public ResultMessage<Article> getByType(@PathVariable String type) {', 'public ResultMessage<ArticleVO> getByType(@PathVariable String type) {'],
  ['return ResultUtil.data(articleService.customGetByType(type));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(articleService.customGetByType(type)));'],
  ['public ResultMessage<Article> save(@RequestBody Article article) {', 'public ResultMessage<ArticleVO> save(@RequestBody Article article) {'],
  ['articleService.save(article);\n          return ResultUtil.data(article);', 'articleService.save(article);\n          return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(article));'],
  ['public ResultMessage<Article> update(@RequestBody Article article, @PathVariable("id") String id) {', 'public ResultMessage<ArticleVO> update(@RequestBody Article article, @PathVariable("id") String id) {'],
  ['return ResultUtil.data(articleService.updateArticle(article));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(articleService.updateArticle(article)));'],
  ['public ResultMessage<Article> updateArticle(', 'public ResultMessage<ArticleVO> updateArticle('],
  ['return ResultUtil.data(articleService.updateArticleType(article));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(articleService.updateArticleType(article)));'],
  ['public ResultMessage<Article> updateStatus(@PathVariable("id") String id, @RequestParam boolean status) {', 'public ResultMessage<Object> updateStatus(@PathVariable("id") String id, @RequestParam boolean status) {'],
])

patch('backend/buyer-api/src/main/java/cn/lili/controller/other/ArticleBuyerController.java', [
  ['public ResultMessage<Article> get(@NotNull(message = "文章ID") @PathVariable("id") String id) {', 'public ResultMessage<ArticleVO> get(@NotNull(message = "文章ID") @PathVariable("id") String id) {'],
  ['return ResultUtil.data(articleService.customGet(id));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(articleService.customGet(id)));'],
  ['public ResultMessage<Article> getByType(@NotNull(message = "文章类型") @PathVariable("type") String type) {', 'public ResultMessage<ArticleVO> getByType(@NotNull(message = "文章类型") @PathVariable("type") String type) {'],
  ['return ResultUtil.data(articleService.customGetByType(type));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(articleService.customGetByType(type)));'],
])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/other/ArticleStoreController.java', [
  ['public ResultMessage<Article> get(@PathVariable String id) {', 'public ResultMessage<ArticleVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(articleService.getById(id));', 'return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(articleService.getById(id)));'],
])

import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/other/ArticleManagerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(/articleService\.save\(article\);\s*\n\s*return ResultUtil\.data\(article\);/, 'articleService.save(article);\n          return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(article));')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 正则替换')

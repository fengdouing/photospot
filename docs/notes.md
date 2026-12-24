# 开发笔记

记录开发过程中踩过的坑，随手按时间倒序写。

## 机位地图筛选后变空白

- 现象：机位地图页按城市筛选后，地图区域变成空白（瓦片没了）。
- 原因：模板里 `v-if="loading"` 会把地图容器整个卸载重建，而高德实例还指向被卸载的旧 DOM。
- 解决：`load()` 结束后 `await nextTick()`，先 destroy 旧实例再重新 `initMap()`。

## 高德地图坐标系

- 高德用 GCJ-02，数据库里存 WGS-84（GPS 原始坐标）。
- `web/src/utils/geo.ts` 做了双向转换，打点和点选都用转换后的坐标。

## EXIF 读不到

- 截图 / 被压缩过的图没有 EXIF，上传接口返回 `hasExif=false`。
- 前端允许手填，或勾选「这是一张截图」。

## 图片地址

- `asset.object_key` 存的是 `files/up/xxx.jpg` 这样的相对 key，返回前端时统一补 `/`。

## Agent 的降级链

- 没有 `AI_API_KEY` 时不能报错，直接走 `RulePlanner`（按 fav_count + 题材的 SQL 推荐）。
- LLM 超时 / 报错 / 事实校验失败同样降级，保证接口不空白。
## JWT 与管理员

- 默认开发密钥写在 `application.yml` 里，**上线必须用环境变量 `JWT_SECRET` 换掉**，否则看过仓库的人都能用它伪造 token。
- token 里只有 `sub`（userId）和过期时间，不带角色；角色每次请求都从 `user.role` 查库，改角色立刻生效。
- 管理员：`user.role = 'ADMIN'`；接口上加 `@AdminRequired`（未登录 401、非管理员 403），目前只有 `GET /api/v1/admin/stats`。
- 已知残余风险：token 有效期 7 天、没有刷新/吊销（登出只是前端删 localStorage）；token 存在 localStorage，有 XSS 风险；登录接口还没有失败次数限流。
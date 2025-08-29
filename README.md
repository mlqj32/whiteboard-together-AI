前端启动：npm run serve 访问localhost:10087即可。

这是一个可以多人协作的画布，你可以创建新白板，亦可以输入他人的画板ID加入白板。

![demo](./img/demo1.png)

画板支持绘制多种图形，右上角会显示当前在线人数，下方可以新建画布。

房主可以限制成员的操作，在只读模式下，成员不能操作画布。

![demo](./img/demo2.png)

这里额外添加了一个绘图AI和一个对话AI（调用第三方API，非本地部署，但是可以在外行面前装逼？）。

![demo](./img/demo3.png)

![demo](./img/demo4.png)

![demo](./img/demo5.png)

本项目核心技术栈：SpringBoot 2.7.5+Vue 3+WebSocket+Canvas

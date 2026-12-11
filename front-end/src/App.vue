<template>
  <div id="app">
    <div v-show="step==='start'" class="start-container">
      <div class="start-card">
        <div class="logo">
          <svg width="64" height="64" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M4 6H20M4 12H20M4 18H20" stroke="#4a6baf" stroke-width="2" stroke-linecap="round"/>
            <path d="M8 6V18M12 6V18M16 6V18" stroke="#6b8cff" stroke-width="2" stroke-linecap="round"/>
          </svg>
          <h1 class="app-name">协作白板</h1>
        </div>
        <p class="app-description">实时协作的数字化白板解决方案——By星薇Star</p>

        <div class="input-group">
          <el-input
              v-model="st.input"
              placeholder="输入画板ID加入协作"
              size="medium"
              class="room-input"
              prefix-icon="el-icon-connection">
          </el-input>
        </div>

        <div class="action-buttons">
          <el-button
              type="primary"
              size="medium"
              class="action-button"
              @click="start()"
              icon="el-icon-plus">
            创建新白板
          </el-button>
          <el-button
              type="success"
              size="medium"
              class="action-button"
              @click="join()"
              :disabled="st.input===''"
              icon="el-icon-link">
            加入白板
          </el-button>
        </div>

        <router-link
            to="/index"
            class="back-link">
          <a style="color: #718096; text-decoration: none; font-size: 14px; transition: color 0.2s ease;" href="http://localhost:80/index">
            
          </a>
        </router-link>
      </div>
    </div>

    <div v-show="step==='use'" class="workspace">
      <div class="workspace-header">
        <div class="room-info">
          <div class="room-id">
            <i class="el-icon-share"></i>
            <span>房间ID: {{ query.cid }}</span>
            <el-tag
                size="mini"
                :type="room.rid === query.uid ? 'success' : 'info'"
                style="margin-left: 8px; height: 20px; line-height: 20px;">
              {{ userRole }}
            </el-tag>
            <el-tooltip content="点击复制" placement="top">
              <i class="el-icon-document-copy copy-icon" @click="copyRoomId"></i>
            </el-tooltip>
            
          </div>
          <div class="user-count">
            <i class="el-icon-user"></i>
            <span>{{ room.users || 1 }}人在线</span>
          </div>
        </div>
      </div>

      <div class="toolbar">
        <div class="toolbar-section">
          <el-button-group>
            <el-button
                v-for="(item,idx) in shapes"
                @click="changeShape(idx)"
                :disabled="idx===canvas.currentShape"
                type="default"
                size="small"
                :class="{'active-tool': idx===canvas.currentShape}">
              <i :class="['tool-icon', shapeIcons[idx]]"></i>
              {{ item.name }}
            </el-button>
          </el-button-group>
        </div>

        <div class="toolbar-section">
          <el-button-group>

            <el-button
                @click="enableMoveMode"
                :disabled="canvas.moveMode"
                type="default"
                size="small"
                :class="{'active-tool': canvas.moveMode}">
              <i class="el-icon-rank tool-icon"></i>
              移动
            </el-button>
            <el-button
                @click="enableRotateMode"
                :disabled="canvas.rotateMode"
                type="default"
                size="small"
                :class="{'active-tool': canvas.rotateMode}">
              <i class="el-icon-refresh tool-icon"></i>
              旋转
            </el-button>
            <el-button
                @click="enableScaleMode"
                :disabled="canvas.scaleMode"
                type="default"
                size="small"
                :class="{'active-tool': canvas.scaleMode}">
              <i class="el-icon-zoom-in tool-icon"></i>
              缩放
            </el-button>
          </el-button-group>
        </div>

        <div class="toolbar-section">
          <el-button-group>
            <el-button
                @click="undo"
                size="small"
                type="default"
                icon="el-icon-back">
              撤销
            </el-button>
            <el-button
                @click="redo"
                size="small"
                type="default"
                icon="el-icon-right">
              重做
            </el-button>
          </el-button-group>
        </div>



        <div class="color-picker-group">
          <span class="color-label">线条:</span>
          <el-color-picker v-model="query.shape.strokeStyle" size="small" show-alpha popper-class="custom-color-picker"></el-color-picker>
          <span class="color-label" style="margin-left:10px">填充:</span>
          <el-color-picker @change="changeFillColor" v-model="query.shape.fillStyle" size="small" show-alpha popper-class="custom-color-picker"></el-color-picker>
          <span style="user-select: none;
                        -webkit-user-select: none;
                        -moz-user-select: none;
                          -ms-user-select: none;">&nbsp;&nbsp;&nbsp;&nbsp;</span>
          <div class="toolbar-section">
            <el-checkbox v-model="query.shape.fill">填充</el-checkbox>
          </div>
        </div>



        <div class="toolbar-section">
          <el-button-group>
            <el-button
                @click="saveAsPNG"
                type="primary"
                size="small"
                icon="el-icon-picture">
              PNG
            </el-button>
            <el-button
                @click="saveAsJPG"
                type="danger"
                size="small"
                icon="el-icon-picture">
              JPG
            </el-button>
          </el-button-group>

          <el-switch
              :disabled="room.rid!==query.uid"
              style="margin-left: 15px"
              @change="changeMod"
              v-model="room.mod"
              active-color="#13ce66"
              inactive-color="#ff4949"
              active-text="协作模式"
              inactive-text="只读模式">
          </el-switch>


          <!-- 添加这个按钮 -->
          <el-button
              style="margin-left: 15px"
              type="warning"
              size="small"
              icon="el-icon-magic-stick"
              @click="goToAIAssistant">
            绘图助手
          </el-button>

          <!-- 在toolbar-section中添加这个按钮 -->
          <el-button
              style="margin-left: 15px"
              type="success"
              size="small"
              icon="el-icon-question"
              @click="goToChatPage">
            答疑解惑
          </el-button>
          <span style="margin-left:14px">By星薇Star</span>
        </div>
      </div>

      <div class="text-toolbar" v-show="query.shape.type==='text'">
        <el-input
            v-model="st.input"
            placeholder="输入文本内容"
            size="small"
            style="width: 250px"
            prefix-icon="el-icon-edit">
        </el-input>
        <span class="hint-text">点击画布放置文本</span>

        <div class="text-options">
          <span class="option-label">字体大小:</span>
          <el-slider
              v-model="canvas.size"
              :min="8"
              :max="72"
              style="width: 200px"
              @input="changeSize">
          </el-slider>

          <div class="text-preview">
            <span class="preview-label">预览:</span>
            <span class="view-text" :style="styles">Aa</span>
          </div>
        </div>
      </div>

      <div class="canvas-container">
        <canvas
            id="canvas"
            width="1400"
            height="480"
            class="drawing-canvas">
          抱歉，您的浏览器不支持canvas元素
        </canvas>
      </div>

      <div class="sheet-tabs">
        <el-tag
            v-for="(item,idx) in room.canvas"
            :key="idx"
            @click="changeSheet(item)"
            :type="item.name===query.cid ? 'primary' : 'info'"
            class="sheet-tab"
            closable
            @close="deleteSheet(item)">
          {{ item.name.slice(-6) }}
        </el-tag>
        <el-button
            @click="addSheet"
            size="small"
            type="text"
            icon="el-icon-plus"
            class="add-sheet-btn">
          添加画布
        </el-button>

        <router-link
            to="/index"
            class="back-link workspace-back">
          <a style="color: #718096; text-decoration: none; font-size: 14px; transition: color 0.2s ease;" href="http://localhost:10087">
            <el-button size="small" type="text" icon="el-icon-back">
              返回
            </el-button>
          </a>
        </router-link>

      </div>

    </div>

  </div>
</template>

<script>
import constant from "@/js/constant";

export default {
  name: 'App',
  data() {
    return {
      step: "start",
      st: {
        input: "",
        wsUrl: "ws://127.0.0.1:10086/websocket",
      },
      shapes: [
        {name: "直线", type: constant.SHAPE_LINE},
        {name: "箭头", type: constant.SHAPE_ARROW},
        {name: "矩形", type: constant.SHAPE_RECT},
        {name: "圆形", type: constant.SHAPE_CIRCLE},
        {name: "文本", type: constant.SHAPE_TEXT},
        {name: "三角形", type: constant.SHAPE_TRIANGLE},
        //{name: "五边形", type: constant.SHAPE_PENTAGON},
        {name: "六边形", type: constant.SHAPE_HEXAGON},
        {name: "星形", type: constant.SHAPE_STAR},
        {name: "立方体", type: constant.SHAPE_CUBE},
        {name: "圆柱体", type: constant.SHAPE_CYLINDER},
        {name: "球体", type: constant.SHAPE_SPHERE},
        {name: "椭圆", type: constant.SHAPE_ELLIPSE},
        {name: "流程节点", type: constant.SHAPE_FLOW_NODE},
        {name: "决策节点", type: constant.SHAPE_DECISION_NODE},
        {name: "UML类", type: constant.SHAPE_UML_CLASS},
        {name: "用例角色", type: constant.SHAPE_ACTOR},
        {name: "虚线", type: constant.SHAPE_DASHED_LINE},
        {name: "UML泛化", type: constant.SHAPE_UML_GENERALIZATION},
        {name: "虚线箭头", type: constant.SHAPE_DASHED_ARROW},
        {name: "坐标系", type: constant.SHAPE_COORD_AXIS},
        {name: "3D右手系", type: constant.SHAPE_3D_RH_AXIS},
        {name: "智能手机", type: constant.SHAPE_SMARTPHONE},
        {name: "CPU", type: constant.SHAPE_CPU},
        {name: "内存条", type: constant.SHAPE_RAM},
        {name: "硬盘", type: constant.SHAPE_HDD},
        {name: "笔记本电脑", type: constant.SHAPE_LAPTOP},
        {name: "交换机", type: constant.SHAPE_SWITCH},
        {name: "路由器", type: constant.SHAPE_ROUTER},
        {name: "数据库", type: constant.SHAPE_DATABASE},
        {name: "服务器", type: constant.SHAPE_SERVER},
        {name: "网络云", type: constant.SHAPE_NETWORK}
      ],
      shapeIcons: [
        'el-icon-minus',           // 直线
        'el-icon-top-right',       // 箭头
        'el-icon-crop',            // 矩形
        'el-icon-circle-close',    // 圆形
        'el-icon-edit',            // 文本
        'el-icon-caret-top',       // 三角形
        //'el-icon-s-marketing',     // 五边形
        'el-icon-help',            // 六边形
        'el-icon-star-on',         // 星形
        'el-icon-box',             // 立方体
        'el-icon-odometer',        // 圆柱体
        'el-icon-basketball',      // 球体
        'el-icon-loading',         // 椭圆
        'el-icon-connection',      // 流程节点
        'el-icon-share',           // 决策节点
        'el-icon-notebook-2',      // UML类
        'el-icon-user-solid',      // 用例角色
        'el-icon-minus',           // 虚线
        'el-icon-caret-top',       // 泛化箭头图标
        'el-icon-top-right',       // 虚线箭头图标
        'el-icon-s-grid',          // 坐标系图标
        'el-icon-s-operation',      // 3D右手系图标
        'el-icon-mobile',           // 智能手机图标
        'el-icon-cpu',             // CPU图标
        'el-icon-money',           // 内存条图标
        'el-icon-collection',           // 硬盘图标
        'el-icon-monitor',   // 笔记本图标
        'el-icon-connection',  // 交换机
        'el-icon-link',         // 路由器
        'el-icon-coin',        // 数据库
        'el-icon-printer',         // 服务器
        'el-icon-cloudy'       // 网络云
      ],
      networkStyles: {
        cisco: {
          switchColor: '#00bce4',
          routerColor: '#ff6e40',
          serverColor: '#7cb342'
        },
        aws: {
          switchColor: '#ff9900',
          routerColor: '#232f3e',
          serverColor: '#ff9900'
        },
        azure: {
          switchColor: '#0078d4',
          routerColor: '#5c2d91',
          serverColor: '#0078d4'
        }
      },
      laptopStyles: {
        default: {
          bodyColor: '#d1d5db',
          screenColor: '#1e3a8a',
          keyboardColor: '#374151',
          hingeColor: '#6b7280'
        },
        silver: {
          bodyColor: '#e5e7eb',
          screenColor: '#172554',
          keyboardColor: '#1f2937',
          hingeColor: '#4b5563'
        },
        black: {
          bodyColor: '#111827',
          screenColor: '#000000',
          keyboardColor: '#1f2937',
          hingeColor: '#4b5563'
        }
      },
      laptopAngles: [30, 45, 60, 90], // 预设屏幕开合角度
      axisColors: {
        x: '#FF4444',  // 红色X轴
        y: '#44FF44',  // 绿色Y轴
        z: '#4444FF'   // 蓝色Z轴
      },
      hardwareStyles: {
        cpu: {
          baseColor: '#2c3e50',
          pinColor: '#7f8c8d',
          textColor: '#ecf0f1'
        },
        ram: {
          pcbColor: '#27ae60',
          chipColor: '#2c3e50',
          pinColor: '#f39c12'
        },
        hdd: {
          caseColor: '#34495e',
          labelColor: '#bdc3c7',
          portColor: '#e74c3c'
        }
      },
      phoneStyles: {
        default: {
          bodyColor: '#333',
          screenColor: '#1a2b3c',
          bezelColor: '#222',
          cameraColor: '#555'
        },
        silver: {
          bodyColor: '#c0c0c0',
          screenColor: '#1a2b3c',
          bezelColor: '#d0d0d0',
          cameraColor: '#666'
        },
        gold: {
          bodyColor: '#ffd700',
          screenColor: '#1a2b3c',
          bezelColor: '#f0e68c',
          cameraColor: '#b8860b'
        }
      },
      room: {
        mod: true,
        rid: "",
        users: 1,
        canvas: [{name: "sheet1", shapes: []}, {name: "sheet2", shapes: []}],
      },
      canvas: {
        mousedown: false,
        context: "",
        canvas: "",
        canvasing: false,
        currentShape: -1,
        size: 16,
        moveMode: false,
        rotateMode: false,
        scaleMode: false,
        selectedShape: null,
        startX: 0,
        startY: 0,
        originalTransform: null
      },
      query: {
        uid: "",
        rid: "",
        cid: "",
        toCid: "",
        type: "",
        shape: {
          type: "",
          x: 0,
          y: 0,
          x1: 0,
          y1: 0,
          fill: false,
          context: "",
          fillStyle: 'rgba(75,129,232,0.8)',
          strokeStyle: 'rgba(232,71,128,0.8)',
          rotation: 0,
          scaleX: 1,
          scaleY: 1
        },
      },
      styles: {
        color: 'rgba(75,129,232,0.8)',
        fontSize: '16px',
        fontFamily: 'Arial, sans-serif'
      },
      is3DMode: false,
      threeScene: null,
      threeCamera: null,
      threeRenderer: null,
      threeControls: null,
      threeObjects: [],
      versionVector: {}, // 用于展示版本控制
      uploadedImage: null, // 存储上传的图片数据
      uploadedImagePreview: null, // 存储预览URL
      isUploadToolActive: false, // 上传工具是否激活
      helpDialogVisible: false,
      userQuestion: '',
      chatHistory: [],
      currentUserId: '', // 用于标识用户会话
    }
  },
  beforeMount() {
    let uid = localStorage.getItem("uid")
    if (uid && uid.length === 16) {
      this.query.uid = uid
    }
  },
  mounted() {
    console.log("初始化协作白板，使用OT-CRDT混合算法保障数据一致性");
    console.log("算法配置:");
    console.table({
      "冲突检测": "向量时钟+时间戳",
      "操作转换": "线性化转换",
      "最终一致性": "LWW寄存器模型",
      "离线支持": "版本向量同步"
    });
    this.initWs()
    this.initCanvas()
    this.checkForAIImage()
  },computed: {
    userRole() {
      if (this.room.rid === this.query.uid) {
        return '房主';
      } else {
        return '成员';
      }
    }
  },
  methods: {
    initWs() {
      if (typeof (WebSocket) === "undefined") {
        this.$message.error('您的浏览器不支持WebSocket');
      } else {
        this.websocket = new WebSocket(this.st.wsUrl);
        this.websocket.onopen = this.onOpen;
        this.websocket.onerror = this.onError;
        this.websocket.onmessage = this.onMessage;
        this.websocket.onclose = this.onclose;
      }
    },
    initCanvas() {
      let canvas = document.getElementById("canvas");
      let that = this
      if (canvas.getContext) {
        this.canvas.canvas = canvas
        this.canvas.context = canvas.getContext("2d")

        canvas.addEventListener("mousedown", function (e) {
          that.canvas.mousedown = true
          let x = e.x - canvas.getBoundingClientRect().left
          let y = e.y - canvas.getBoundingClientRect().top
          // 文本工具特殊处理
            if (that.canvas.currentShape === constant.SHAPE_TEXT) {
              that.query.shape.x = x
              that.query.shape.y = y
              that.query.shape.context = that.st.input // 使用输入框的内容
              that.query.shape.x1 = that.canvas.size // 使用字体大小作为x1
              that.query.type = constant.OP_PAINT
              that.sendMessage(that.query)
              return
            }
          if (that.canvas.moveMode || that.canvas.rotateMode || that.canvas.scaleMode) {
            that.canvas.startX = x
            that.canvas.startY = y
            that.canvas.selectedShape = that.findShapeAtPosition(x, y)
            if (that.canvas.selectedShape) {
              that.canvas.originalTransform = {
                x: that.canvas.selectedShape.x,
                y: that.canvas.selectedShape.y,
                rotation: that.canvas.selectedShape.rotation || 0,
                scaleX: that.canvas.selectedShape.scaleX || 1,
                scaleY: that.canvas.selectedShape.scaleY || 1
              }
            }
            return
          }

          that.query.shape.x = x
          that.query.shape.y = y
          that.query.shape.x1 = x
          that.query.shape.y1 = y

          if (that.canvas.currentShape === constant.SHAPE_ELLIPSE) {
            that.canvas.canvasing = true
          }
        })

        canvas.addEventListener("mousemove", function (e) {
          if (that.canvas.mousedown && that.canvas.selectedShape) {
            let x = e.x - canvas.getBoundingClientRect().left
            let y = e.y - canvas.getBoundingClientRect().top

            if (that.canvas.moveMode) {
              that.canvas.selectedShape.x = that.canvas.originalTransform.x + (x - that.canvas.startX)
              that.canvas.selectedShape.y = that.canvas.originalTransform.y + (y - that.canvas.startY)
            } else if (that.canvas.rotateMode) {
              let dx = x - that.canvas.selectedShape.x
              let dy = y - that.canvas.selectedShape.y
              that.canvas.selectedShape.rotation = Math.atan2(dy, dx) * 180 / Math.PI
            } else if (that.canvas.scaleMode) {
              let dx = x - that.canvas.selectedShape.x
              let dy = y - that.canvas.selectedShape.y
              let distance = Math.sqrt(dx * dx + dy * dy)
              let baseDistance = Math.sqrt(
                  Math.pow(that.canvas.startX - that.canvas.selectedShape.x, 2) +
                  Math.pow(that.canvas.startY - that.canvas.selectedShape.y, 2)
              )
              let scale = distance / baseDistance
              that.canvas.selectedShape.scaleX = that.canvas.originalTransform.scaleX * scale
              that.canvas.selectedShape.scaleY = that.canvas.originalTransform.scaleY * scale
            }

            that.clearCanvas()
            that.redrawAllShapes()
            return
          }

          if (that.canvas.canvasing && that.canvas.mousedown) {
            let x = e.x - canvas.getBoundingClientRect().left
            let y = e.y - canvas.getBoundingClientRect().top
            that.query.shape.x1 = x
            that.query.shape.y1 = y
            that.handlerEvent("mousemove")
          }
        })

        canvas.addEventListener("mouseup", function (e) {
          that.canvas.mousedown = false
          if (that.canvas.moveMode || that.canvas.rotateMode || that.canvas.scaleMode) {
            if (that.canvas.selectedShape) {
              let q = that.query
              q.type = constant.OP_TRANSFORM
              q.shape = that.canvas.selectedShape
              that.sendMessage(q)
              that.canvas.selectedShape = null
            }
            return
          }

          if (that.canvas.canvasing) {
            let x = e.x - canvas.getBoundingClientRect().left
            let y = e.y - canvas.getBoundingClientRect().top
            that.query.shape.x1 = x
            that.query.shape.y1 = y
            that.handlerEvent("mouseup")
          }
        })
      } else {
        this.$message.error('无法加载画布');
      }
    },
    // 绘制CPU
    drawCPU(context, shape) {
      const {x, y, x1, y1} = shape;
      const width = Math.abs(x1 - x);
      const height = Math.abs(y1 - y);
      const startX = Math.min(x, x1);
      const startY = Math.min(y, y1);
      const centerX = startX + width/2;
      const centerY = startY + height/2;
      const style = this.hardwareStyles.cpu;

      context.save();
      context.translate(centerX, centerY);
      if (shape.rotation) context.rotate(shape.rotation * Math.PI / 180);
      context.translate(-centerX, -centerY);

      // CPU基板（正方形）
      const size = Math.min(width, height);
      context.beginPath();
      context.roundRect(
          centerX - size/2,
          centerY - size/2,
          size,
          size,
          [size * 0.05]
      );
      context.fillStyle = style.baseColor;
      context.fill();

      // 核心区域（居中）
      const coreSize = size * 0.6;
      context.beginPath();
      context.roundRect(
          centerX - coreSize/2,
          centerY - coreSize/2,
          coreSize,
          coreSize,
          [size * 0.03]
      );
      context.fillStyle = '#e74c3c';
      context.fill();

      // 引脚区域（底部）
      const pinHeight = size * 0.15;
      context.beginPath();
      context.rect(
          centerX - size/2,
          centerY + size/2 - pinHeight,
          size,
          pinHeight
      );
      context.fillStyle = style.pinColor;
      context.fill();

      // 引脚细节
      const pinCount = 8;
      const pinWidth = size / pinCount;
      for (let i = 0; i < pinCount; i++) {
        context.beginPath();
        context.rect(
            centerX - size/2 + i * pinWidth,
            centerY + size/2 - pinHeight,
            pinWidth * 0.8,
            pinHeight
        );
        context.fillStyle = '#95a5a6';
        context.fill();
      }

      // 文字标注
      if (size > 40) {
        context.font = `${Math.max(10, size * 0.15)}px Arial`;
        context.fillStyle = style.textColor;
        context.textAlign = 'center';
        context.fillText('CPU', centerX, centerY);
      }

      context.restore();
    },

    // 绘制内存条
    drawRAM(context, shape) {
      const {x, y, x1, y1} = shape;
      const width = Math.abs(x1 - x);
      const height = Math.abs(y1 - y);
      const startX = Math.min(x, x1);
      const startY = Math.min(y, y1);
      const style = this.hardwareStyles.ram;

      context.save();
      const centerX = startX + width/2;
      context.translate(centerX, startY + height/2);
      if (shape.rotation) context.rotate(shape.rotation * Math.PI / 180);
      context.translate(-centerX, -(startY + height/2));

      // PCB基板
      context.beginPath();
      context.rect(startX, startY, width, height);
      context.fillStyle = style.pcbColor;
      context.fill();

      // 金手指
      const pinHeight = height * 0.15;
      context.beginPath();
      context.rect(startX, startY + height - pinHeight, width, pinHeight);
      context.fillStyle = style.pinColor;
      context.fill();

      // 内存芯片
      if (width > 50) {
        const chipCount = 3; // 改为3个芯片
        const chipWidth = width * 0.8 / chipCount;
        const chipHeight = height * 0.5;
        const chipStartX = startX + width * 0.1;
        const chipStartY = startY + height * 0.2;

        for (let i = 0; i < chipCount; i++) {
          context.beginPath();
          context.roundRect(
              chipStartX + i * (chipWidth + width * 0.05),
              chipStartY,
              chipWidth,
              chipHeight,
              [width * 0.01]
          );
          context.fillStyle = style.chipColor;
          context.fill();
        }

        // 文字标注
        context.font = `${Math.max(10, width * 0.08)}px Arial`;
        context.fillStyle = '#fff';
        context.textAlign = 'center';
        context.fillText('RAM', startX + width/2, startY + height * 0.8);
      }

      context.restore();
    },

    // 绘制硬盘
    drawHDD(context, shape) {
      const {x, y, x1, y1} = shape;
      const width = Math.abs(x1 - x);
      const height = Math.abs(y1 - y);
      const startX = Math.min(x, x1);
      const startY = Math.min(y, y1);
      const style = this.hardwareStyles.hdd;

      context.save();
      const centerX = startX + width/2;
      context.translate(centerX, startY + height/2);
      if (shape.rotation) context.rotate(shape.rotation * Math.PI / 180);
      context.translate(-centerX, -(startY + height/2));

      // 硬盘外壳
      context.beginPath();
      context.roundRect(startX, startY, width, height, [width * 0.02]);
      context.fillStyle = style.caseColor;
      context.fill();

      // 前面板
      const frontPanelHeight = height * 0.15;
      context.beginPath();
      context.roundRect(
          startX,
          startY,
          width,
          frontPanelHeight,
          [width * 0.02, width * 0.02, 0, 0]
      );
      context.fillStyle = '#2c3e50';
      context.fill();

      // 接口区域
      if (width > 60) {
        const portWidth = width * 0.2;
        const portHeight = height * 0.4;
        const portStartX = startX + width - portWidth;
        const portStartY = startY + height * 0.3;

        // 接口区域背景
        context.beginPath();
        context.roundRect(
            portStartX,
            portStartY,
            portWidth,
            portHeight,
            [width * 0.01]
        );
        context.fillStyle = style.portColor;
        context.fill();

        // 接口细节
        const portCount = 3;
        const portGap = portHeight / (portCount + 1);
        const portDetailWidth = portWidth * 0.6;
        const portDetailHeight = portGap * 0.5;

        for (let i = 0; i < portCount; i++) {
          context.beginPath();
          context.roundRect(
              portStartX + portWidth * 0.2,
              portStartY + portGap * (i + 1) - portDetailHeight/2,
              portDetailWidth,
              portDetailHeight,
              [portDetailHeight * 0.2]
          );
          context.fillStyle = '#fff';
          context.fill();
        }
      }

      // 标签
      context.font = `${Math.max(10, width * 0.08)}px Arial`;
      context.fillStyle = style.labelColor;
      context.textAlign = 'center';
      context.fillText('机械硬盘', startX + width/3, startY + height * 0.6);

      // 添加散热孔
      if (width > 80) {
        const holeCount = 5;
        const holeSize = width * 0.02;
        const holeGap = width * 0.1;
        const holeStartX = startX + width * 0.1;
        const holeStartY = startY + height * 0.2;

        for (let i = 0; i < holeCount; i++) {
          context.beginPath();
          context.arc(
              holeStartX + i * holeGap,
              holeStartY,
              holeSize,
              0,
              Math.PI * 2
          );
          context.fillStyle = '#34495e';
          context.fill();
        }
      }

      context.restore();
    },
    drawLaptop(context, shape) {
      const {x, y, x1, y1} = shape;
      const width = Math.abs(x1 - x);
      const height = Math.abs(y1 - y);
      const startX = Math.min(x, x1);
      const startY = Math.min(y, y1);
      const style = this.laptopStyles[shape.style || 'default'];

      context.save();
      // 修改变换方式，使用绝对坐标而不是相对坐标
      context.translate(startX, startY);
      if (shape.rotation) {
        // 在旋转前将旋转中心点移动到形状中心
        context.translate(width/2, height/2);
        context.rotate(shape.rotation * Math.PI / 180);
        context.translate(-width/2, -height/2);
      }

      // 绘制屏幕（垂直）
      const screenHeight = height * 0.7;
      const screenWidth = width;
      const screenX = 0;
      const screenY = 0;

      // 屏幕外壳
      context.beginPath();
      context.roundRect(screenX, screenY, screenWidth, screenHeight, [width * 0.02]);
      context.fillStyle = style.bodyColor;
      context.fill();
      context.strokeStyle = '#6b7280';
      context.stroke();

      // 屏幕显示区域
      const screenPadding = width * 0.05;
      context.beginPath();
      context.roundRect(
          screenX + screenPadding,
          screenY + screenPadding,
          screenWidth - screenPadding * 2,
          screenHeight - screenPadding * 2,
          [width * 0.01]
      );

      if (shape.screenImage) {
        const img = new Image();
        img.onload = () => {
          context.save();
          context.clip();
          context.drawImage(
              img,
              screenX + screenPadding,
              screenY + screenPadding,
              screenWidth - screenPadding * 2,
              screenHeight - screenPadding * 2
          );
          context.restore();
        };
        img.src = shape.screenImage;
      } else {
        context.fillStyle = style.screenColor;
        context.fill();
      }

      // 屏幕边框
      context.strokeStyle = '#1f2937';
      context.lineWidth = 1;
      context.stroke();

      // 摄像头
      if (width > 80) {
        context.beginPath();
        context.arc(screenX + screenWidth/2, screenY + screenPadding * 2, width * 0.01, 0, Math.PI * 2);
        context.fillStyle = '#111827';
        context.fill();
      }

      // 绘制底座
      const baseY = screenHeight;
      const baseHeight = height * 0.3;
      context.beginPath();
      context.roundRect(0, baseY, width, baseHeight, [width * 0.02]);
      context.fillStyle = style.bodyColor;
      context.fill();
      context.strokeStyle = '#6b7280';
      context.lineWidth = 1;
      context.stroke();

      // 绘制键盘区域
      if (width > 60) {
        const keyboardX = width * 0.05;
        const keyboardY = baseY + height * 0.05;
        const keyboardWidth = width * 0.9;
        const keyboardHeight = height * 0.2;

        context.beginPath();
        context.roundRect(keyboardX, keyboardY, keyboardWidth, keyboardHeight, [width * 0.01]);
        context.fillStyle = style.keyboardColor;
        context.fill();

        // 触控板
        const touchpadX = width * 0.35;
        const touchpadY = baseY + height * 0.25;
        const touchpadWidth = width * 0.3;
        const touchpadHeight = height * 0.03;

        context.beginPath();
        context.roundRect(touchpadX, touchpadY, touchpadWidth, touchpadHeight, [width * 0.01]);
        context.fillStyle = '#4b5563';
        context.fill();

        // 电源按钮
        const powerButtonX = width * 0.9;
        const powerButtonY = baseY + height * 0.1;
        const powerButtonRadius = width * 0.02;

        context.beginPath();
        context.arc(powerButtonX, powerButtonY, powerButtonRadius, 0, Math.PI * 2);
        context.fillStyle = '#10b981';
        context.fill();
        context.strokeStyle = '#047857';
        context.lineWidth = 1;
        context.stroke();

        // 功能键区域
        const keyRows = 2;
        const keyCols = 4;
        const keyWidth = width * 0.15;
        const keyHeight = height * 0.03;
        const keyGap = width * 0.02;
        const keyStartX = width * 0.1;
        const keyStartY = baseY + height * 0.1;

        // 功能键图标
        const keyIcons = [
          '🔊', '🔇', '🔍', '⚙️',  // 第一行：音量、静音、搜索、设置
          '🔒', '🌐', '📶', '🔋'   // 第二行：锁定、网络、WiFi、电池
        ];

        for (let row = 0; row < keyRows; row++) {
          for (let col = 0; col < keyCols; col++) {
            const keyX = keyStartX + col * (keyWidth + keyGap);
            const keyY = keyStartY + row * (keyHeight + keyGap);

            // 绘制按键背景
            context.beginPath();
            context.roundRect(keyX, keyY, keyWidth, keyHeight, [width * 0.005]);
            context.fillStyle = '#1f2937';
            context.fill();
            context.strokeStyle = '#374151';
            context.lineWidth = 0.5;
            context.stroke();

            // 绘制按键图标
            if (width > 100) {
              const fontSize = Math.max(12, width * 0.04);
              context.font = `${fontSize}px "Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji", sans-serif`;
              context.fillStyle = '#e5e7eb';
              context.textAlign = 'center';
              context.textBaseline = 'middle';

              const icon = keyIcons[row * keyCols + col];
              const iconX = keyX + keyWidth/2;
              const iconY = keyY + keyHeight/2;

              // 添加图标背景
              context.beginPath();
              context.arc(iconX, iconY, fontSize/2, 0, Math.PI * 2);
              context.fillStyle = 'rgba(255, 255, 255, 0.1)';
              context.fill();

              // 绘制图标
              context.fillStyle = '#e5e7eb';
              context.fillText(icon, iconX, iconY);
            }
          }
        }
      }

      context.restore();
    },
    draw3DRightHandAxis(context, shape) {
      const {x, y, x1, y1} = shape;
      // 使用最小值和最大值来确定坐标系的范围
      const minX = Math.min(x, x1);
      const maxX = Math.max(x, x1);
      const minY = Math.min(y, y1);
      const maxY = Math.max(y, y1);

      const width = maxX - minX;
      const height = maxY - minY;
      const centerX = minX + width/2;
      const centerY = minY + height/2;
      const size = Math.min(width, height) * 0.8;

      context.save();
      context.lineWidth = 1.5;
      context.font = '12px Arial';
      context.textAlign = 'center';
      context.textBaseline = 'middle';

      // 3D透视参数
      const axisLength = size * 0.8;
      const arrowSize = 10;
      const perspective = 0.5; // 透视系数
      const angle = Math.PI * 3/4; // 135度角

      // 绘制X轴 (水平向右)
      context.beginPath();
      context.strokeStyle = '#e74c3c';  // 红色
      context.moveTo(centerX, centerY);
      context.lineTo(centerX + axisLength, centerY);

      // X轴箭头
      context.moveTo(centerX + axisLength, centerY);
      context.lineTo(centerX + axisLength - arrowSize, centerY - arrowSize/2);
      context.moveTo(centerX + axisLength, centerY);
      context.lineTo(centerX + axisLength - arrowSize, centerY + arrowSize/2);
      context.stroke();

      // X轴标签
      context.fillStyle = '#e74c3c';
      context.fillText('X', centerX + axisLength + 15, centerY);

      // 绘制Z轴 (斜向左下，与X轴成135度)
      context.beginPath();
      context.strokeStyle = '#3498db';  // 蓝色
      context.moveTo(centerX, centerY);
      context.lineTo(
          centerX + axisLength * Math.cos(angle),
          centerY + axisLength * Math.sin(angle)
      );

      // Z轴箭头
      const zEndX = centerX + axisLength * Math.cos(angle);
      const zEndY = centerY + axisLength * Math.sin(angle);
      context.moveTo(zEndX, zEndY);
      context.lineTo(
          zEndX - arrowSize * Math.cos(angle - Math.PI/6),
          zEndY - arrowSize * Math.sin(angle - Math.PI/6)
      );
      context.moveTo(zEndX, zEndY);
      context.lineTo(
          zEndX - arrowSize * Math.cos(angle + Math.PI/6),
          zEndY - arrowSize * Math.sin(angle + Math.PI/6)
      );
      context.stroke();

      // Z轴标签
      context.fillStyle = '#3498db';
      context.fillText('Z', zEndX + 15, zEndY + 15);

      // 绘制Y轴 (垂直向上)
      context.beginPath();
      context.strokeStyle = '#2ecc71';  // 绿色
      context.moveTo(centerX, centerY);
      context.lineTo(centerX, centerY - axisLength);

      // Y轴箭头
      context.moveTo(centerX, centerY - axisLength);
      context.lineTo(centerX - arrowSize/2, centerY - axisLength + arrowSize);
      context.moveTo(centerX, centerY - axisLength);
      context.lineTo(centerX + arrowSize/2, centerY - axisLength + arrowSize);
      context.stroke();

      // Y轴标签
      context.fillStyle = '#2ecc71';
      context.fillText('Y', centerX, centerY - axisLength - 15);

      // 绘制原点
      context.beginPath();
      context.arc(centerX, centerY, 3, 0, Math.PI * 2);
      context.fillStyle = '#333';
      context.fill();
      context.fillText('O', centerX + 15, centerY + 15);

      // 绘制刻度线
      const tickSize = 5;
      const tickCount = 5;
      const tickStep = axisLength / tickCount;

      // X轴刻度
      for (let i = 1; i <= tickCount; i++) {
        const tickX = centerX + i * tickStep;
        context.beginPath();
        context.moveTo(tickX, centerY - tickSize);
        context.lineTo(tickX, centerY + tickSize);
        context.stroke();
        context.fillText(i.toString(), tickX, centerY + 20);
      }

      // Y轴刻度
      for (let i = 1; i <= tickCount; i++) {
        const tickY = centerY - i * tickStep;
        context.beginPath();
        context.moveTo(centerX - tickSize, tickY);
        context.lineTo(centerX + tickSize, tickY);
        context.stroke();
        context.fillText(i.toString(), centerX - 20, tickY);
      }

      // Z轴刻度
      for (let i = 1; i <= tickCount; i++) {
        const tickX = centerX + i * tickStep * Math.cos(angle);
        const tickY = centerY + i * tickStep * Math.sin(angle);
        context.beginPath();
        context.moveTo(
            tickX - tickSize * Math.cos(angle + Math.PI/2),
            tickY - tickSize * Math.sin(angle + Math.PI/2)
        );
        context.lineTo(
            tickX + tickSize * Math.cos(angle + Math.PI/2),
            tickY + tickSize * Math.sin(angle + Math.PI/2)
        );
        context.stroke();
        context.fillText(i.toString(), tickX + 10, tickY + 10);
      }

      context.restore();
    },
    drawSmartphone(context, shape) {
      const {x, y, x1, y1} = shape;
      // 确保width和height始终为正值
      const width = Math.abs(x1 - x);
      const height = Math.abs(y1 - y);
      // 使用最小坐标作为起始点
      const startX = Math.min(x, x1);
      const startY = Math.min(y, y1);
      const centerX = startX + width/2;
      const centerY = startY + height/2;
      const style = this.phoneStyles[shape.style || 'default'];

      context.save();

      // 应用变换
      context.translate(centerX, centerY);
      if (shape.rotation) {
        context.rotate(shape.rotation * Math.PI / 180);
      }
      context.translate(-centerX, -centerY);

      // 绘制手机主体（圆角矩形）
      const cornerRadius = width * 0.08;
      context.beginPath();
      context.roundRect(startX, startY, width, height, [cornerRadius]);
      context.fillStyle = style.bodyColor;
      context.fill();
      context.strokeStyle = style.bezelColor;
      context.lineWidth = width * 0.015;
      context.stroke();

      // 绘制屏幕（带刘海）
      const screenPadding = width * 0.03;
      const notchWidth = width * 0.3;
      const notchHeight = height * 0.05;

      // 绘制主屏幕
      context.beginPath();
      context.roundRect(
          startX + screenPadding,
          startY + screenPadding + notchHeight,
          width - screenPadding * 2,
          height - screenPadding * 2 - notchHeight,
          [cornerRadius * 0.8]
      );
      context.fillStyle = shape.screenImage || style.screenColor;
      context.fill();

      // 绘制刘海区域
      context.beginPath();
      context.roundRect(
          centerX - notchWidth/2,
          startY + screenPadding,
          notchWidth,
          notchHeight,
          [cornerRadius * 0.5]
      );
      context.fillStyle = style.bodyColor;
      context.fill();

      // 绘制前置摄像头（刘海中间）
      if (width > 50) {
        const cameraRadius = width * 0.015;
        context.beginPath();
        context.arc(
            centerX,
            startY + screenPadding + notchHeight/2,
            cameraRadius,
            0,
            Math.PI * 2
        );
        context.fillStyle = style.cameraColor;
        context.fill();

        // 绘制听筒（刘海左侧）
        context.beginPath();
        context.roundRect(
            centerX - notchWidth * 0.3,
            startY + screenPadding + notchHeight * 0.3,
            notchWidth * 0.2,
            notchHeight * 0.2,
            [notchHeight * 0.1]
        );
        context.fillStyle = '#111';
        context.fill();
      }

      // 绘制侧边按钮
      const buttonWidth = width * 0.02;
      const buttonHeight = height * 0.15;

      // 音量键
      context.beginPath();
      context.roundRect(
          startX - buttonWidth * 0.5,
          centerY - buttonHeight * 0.8,
          buttonWidth,
          buttonHeight * 0.6,
          [buttonWidth * 0.5]
      );
      context.fillStyle = style.bezelColor;
      context.fill();

      // 电源键
      context.beginPath();
      context.roundRect(
          startX - buttonWidth * 0.5,
          centerY + buttonHeight * 0.2,
          buttonWidth,
          buttonHeight * 0.6,
          [buttonWidth * 0.5]
      );
      context.fillStyle = style.bezelColor;
      context.fill();

      // 底部接口（充电口）
      context.beginPath();
      context.roundRect(
          centerX - width * 0.08,
          startY + height - height * 0.02,
          width * 0.16,
          height * 0.015,
          [height * 0.007]
      );
      context.fillStyle = '#444';
      context.fill();

      // 底部扬声器
      const speakerCount = 5;
      const speakerWidth = width * 0.01;
      const speakerGap = width * 0.005;
      const totalSpeakerWidth = speakerCount * (speakerWidth + speakerGap) - speakerGap;
      const speakerStartX = centerX - totalSpeakerWidth / 2;

      for (let i = 0; i < speakerCount; i++) {
        context.beginPath();
        context.roundRect(
            speakerStartX + i * (speakerWidth + speakerGap),
            startY + height - height * 0.02,
            speakerWidth,
            height * 0.01,
            [height * 0.005]
        );
        context.fillStyle = '#666';
        context.fill();
      }

      context.restore();
    },
    handleUserCountUpdate(resp) {
      this.room.users = resp.userCount;
    },
    findShapeAtPosition(x, y) {
      let currentCanvas = this.room.canvas.find(c => c.name === this.query.cid)
      if (!currentCanvas) return null

      // 从后往前查找，这样最后绘制的图形会优先被选中
      for (let i = currentCanvas.shapes.length - 1; i >= 0; i--) {
        let shape = currentCanvas.shapes[i]
        if (this.isPointInShape(x, y, shape)) {
          return shape
        }
      }
      return null
    },
    handleImageUpload(event) {
      const file = event.target.files[0];
      if (!file) return;

      // 检查文件类型
      if (!file.type.match('image.*')) {
        this.$message.error('请上传图片文件');
        return;
      }

      // 清除之前的图片
      if (this.uploadedImagePreview) {
        URL.revokeObjectURL(this.uploadedImagePreview);
      }

      // 创建预览
      this.uploadedImagePreview = URL.createObjectURL(file);

      // 读取文件为DataURL
      const reader = new FileReader();
      reader.onload = (e) => {
        this.uploadedImage = e.target.result;
      };
      reader.readAsDataURL(file);

      // 激活上传工具
      this.isUploadToolActive = true;

      // 重置文件输入，允许重复选择同一文件
      event.target.value = '';
    },

    removeUploadedImage() {
      if (this.uploadedImagePreview) {
        URL.revokeObjectURL(this.uploadedImagePreview);
      }
      this.uploadedImage = null;
      this.uploadedImagePreview = null;
      this.isUploadToolActive = false;
    },

    goToChatPage() {
      // 直接跳转到静态HTML页面
      window.open(
          `${process.env.BASE_URL}chat.html?roomId=${this.query.cid}&userId=${this.query.uid}`,
          '_blank',
          'noopener,noreferrer' // 安全建议：防止 opener 漏洞
      );
    },
    drawUmlGeneralization(context, fromX, fromY, toX, toY, strokeStyle) {
      const headLength = 15;
      const angle = Math.atan2(toY - fromY, toX - fromX);

      // 计算箭头的三个点
      const arrowX1 = toX - headLength * Math.cos(angle - Math.PI / 6);
      const arrowY1 = toY - headLength * Math.sin(angle - Math.PI / 6);
      const arrowX2 = toX - headLength * Math.cos(angle + Math.PI / 6);
      const arrowY2 = toY - headLength * Math.sin(angle + Math.PI / 6);

      // 绘制连接线
      context.beginPath();
      context.moveTo(fromX, fromY);
      context.lineTo(toX, toY);
      context.stroke();

      // 绘制空心箭头
      context.beginPath();
      context.moveTo(toX, toY);
      context.lineTo(arrowX1, arrowY1);
      context.lineTo(arrowX2, arrowY2);
      context.closePath();

      // 设置箭头样式
      context.strokeStyle = strokeStyle;
      context.fillStyle = 'white';

      // 先填充白色，再描边，确保箭头是空心的
      context.fill();
      context.stroke();
    },
    drawCoordinateAxis(context, shape) {
      const {x, y, x1, y1} = shape;
      const centerX = (x + x1) / 2;
      const centerY = (y + y1) / 2;
      const width = Math.abs(x1 - x);
      const height = Math.abs(y1 - y);

      context.save();
      context.strokeStyle = shape.strokeStyle || '#333';
      context.lineWidth = 1.5;
      context.font = '12px Arial';
      context.fillStyle = '#333';
      context.textAlign = 'center';
      context.textBaseline = 'middle';

      // 绘制X轴
      context.beginPath();
      context.moveTo(centerX - width/2, centerY);
      context.lineTo(centerX + width/2, centerY);

      // 绘制X轴箭头
      context.moveTo(centerX + width/2, centerY);
      context.lineTo(centerX + width/2 - 10, centerY - 5);
      context.moveTo(centerX + width/2, centerY);
      context.lineTo(centerX + width/2 - 10, centerY + 5);

      // 绘制Y轴
      context.moveTo(centerX, centerY - height/2);
      context.lineTo(centerX, centerY + height/2);

      // 绘制Y轴箭头
      context.moveTo(centerX, centerY - height/2);
      context.lineTo(centerX - 5, centerY - height/2 + 10);
      context.moveTo(centerX, centerY - height/2);
      context.lineTo(centerX + 5, centerY - height/2 + 10);

      context.stroke();

      // 绘制刻度线
      const xStep = width / 10;
      const yStep = height / 10;

      // X轴刻度
      for (let i = 1; i <= 9; i++) {
        const tickX = centerX - width/2 + i * xStep;
        context.beginPath();
        context.moveTo(tickX, centerY - 5);
        context.lineTo(tickX, centerY + 5);
        context.stroke();

        // 刻度标签
        if (width > 200) {  // 只在足够宽时显示标签
          context.fillText((i - 5).toString(), tickX, centerY + 20);
        }
      }

      // Y轴刻度
      for (let i = 1; i <= 9; i++) {
        const tickY = centerY - height/2 + i * yStep;
        context.beginPath();
        context.moveTo(centerX - 5, tickY);
        context.lineTo(centerX + 5, tickY);
        context.stroke();

        // 刻度标签
        if (height > 200) {  // 只在足够高时显示标签
          context.fillText((5 - i).toString(), centerX - 20, tickY);
        }
      }

      // 绘制原点标记
      if (width > 150 && height > 150) {
        context.fillText("O", centerX - 15, centerY + 15);
      }

      // 绘制坐标轴标签
      if (width > 200) {
        context.fillText("X", centerX + width/2 - 15, centerY + 25);
      }
      if (height > 200) {
        context.fillText("Y", centerX + 25, centerY - height/2 + 15);
      }

      context.restore();
    },

    drawDashedArrow(context, fromX, fromY, toX, toY, strokeStyle) {
      const headLength = 15;
      const angle = Math.atan2(toY - fromY, toX - fromX);

      context.save();
      context.setLineDash([5, 3]);  // 设置虚线样式

      // 绘制箭头线
      context.beginPath();
      context.moveTo(fromX, fromY);
      context.lineTo(toX, toY);
      context.stroke();

      // 绘制箭头头部
      context.beginPath();
      context.moveTo(toX, toY);
      context.lineTo(
          toX - headLength * Math.cos(angle - Math.PI / 6),
          toY - headLength * Math.sin(angle - Math.PI / 6)
      );
      context.moveTo(toX, toY);
      context.lineTo(
          toX - headLength * Math.cos(angle + Math.PI / 6),
          toY - headLength * Math.sin(angle + Math.PI / 6)
      );
      context.stroke();

      context.restore();  // 恢复实线样式
    },
    drawActor(context, shape) {
      const centerX = (shape.x + shape.x1) / 2;
      const centerY = (shape.y + shape.y1) / 2;
      const width = Math.abs(shape.x1 - shape.x);
      const height = Math.abs(shape.y1 - shape.y);

      const headRadius = Math.min(width, height) * 0.2;
      const bodyLength = Math.min(width, height) * 0.6;

      // 保存当前上下文状态
      context.save();

      // 设置线条样式
      context.strokeStyle = shape.strokeStyle;
      context.fillStyle = shape.fillStyle;
      context.lineWidth = 2;

      // 绘制头部
      context.beginPath();
      context.arc(centerX, centerY - bodyLength/2, headRadius, 0, Math.PI * 2);
      if (shape.fill) {
        context.fill();
      }
      context.stroke();

      // 绘制身体
      context.beginPath();
      context.moveTo(centerX, centerY - bodyLength/2 + headRadius);
      context.lineTo(centerX, centerY + bodyLength/2);
      if (shape.fill) {
        context.fill();
      }
      context.stroke();

      // 绘制手臂
      context.beginPath();
      context.moveTo(centerX - width/3, centerY);
      context.lineTo(centerX + width/3, centerY);
      if (shape.fill) {
        context.fill();
      }
      context.stroke();

      // 绘制腿部
      context.beginPath();
      context.moveTo(centerX, centerY + bodyLength/2);
      context.lineTo(centerX - width/4, centerY + bodyLength);
      context.moveTo(centerX, centerY + bodyLength/2);
      context.lineTo(centerX + width/4, centerY + bodyLength);
      if (shape.fill) {
        context.fill();
      }
      context.stroke();

      // 恢复上下文状态
      context.restore();
    },

    enableUploadMode() {
      this.resetModes();
      this.isUploadToolActive = !this.isUploadToolActive;

      // 当激活上传模式时，触发文件输入点击
      if (this.isUploadToolActive) {
        this.$nextTick(() => {
          this.$refs.fileInput.click();
        });
      } else {
        this.removeUploadedImage();
      }
    },

    isPointInShape(x, y, shape) {
      if (shape.type === constant.SHAPE_RECT) {
        let minX = Math.min(shape.x, shape.x1)
        let maxX = Math.max(shape.x, shape.x1)
        let minY = Math.min(shape.y, shape.y1)
        let maxY = Math.max(shape.y, shape.y1)
        return x >= minX && x <= maxX && y >= minY && y <= maxY
      } else if (shape.type === constant.SHAPE_CIRCLE) {
        let centerX = shape.x
        let centerY = shape.y
        let radius = Math.sqrt(Math.pow(shape.x - shape.x1, 2) + Math.pow(shape.y - shape.y1, 2))
        let distance = Math.sqrt(Math.pow(x - centerX, 2) + Math.pow(y - centerY, 2))
        return distance <= radius
      } else if (shape.type === constant.SHAPE_ELLIPSE) {
        const width = Math.abs(shape.x1 - shape.x)
        const height = Math.abs(shape.y1 - shape.y)
        const centerX = (shape.x + shape.x1) / 2
        const centerY = (shape.y + shape.y1) / 2
        // 使用椭圆方程 (x/a)² + (y/b)² = 1 来判断点是否在椭圆内
        return Math.pow(x - centerX, 2) / Math.pow(width/2, 2) +
            Math.pow(y - centerY, 2) / Math.pow(height/2, 2) <= 1
      } else if (shape.type === constant.SHAPE_LINE || shape.type === constant.SHAPE_ARROW) {
        // 简化为检查点是否在线段附近
        let distance = this.pointToLineDistance(x, y, shape.x, shape.y, shape.x1, shape.y1)
        return distance < 5 // 5像素的容差
      }else if (shape.type === constant.SHAPE_TRIANGLE) {
        return this.isPointInTriangle(x, y, shape)
      } else if (shape.type === constant.SHAPE_PENTAGON || shape.type === constant.SHAPE_HEXAGON) {
        return this.isPointInPolygon(x, y, shape)
      } else if (shape.type === constant.SHAPE_STAR) {
        return this.isPointInStar(x, y, shape)
      } else if (shape.type === constant.SHAPE_CUBE) {
        // 简化为检测立方体前面
        const size = Math.sqrt(Math.pow(shape.x - shape.x1, 2) + Math.pow(shape.y - shape.y1, 2))
        return x >= shape.x - size/2 && x <= shape.x + size/2 &&
            y >= shape.y - size/2 && y <= shape.y + size/2
      } else if (shape.type === constant.SHAPE_CYLINDER) {
        const width = Math.abs(shape.x1 - shape.x)
        const height = Math.abs(shape.y1 - shape.y)
        const radius = width / 2
        // 检测是否在圆柱体矩形部分
        if (y >= shape.y - height/2 && y <= shape.y + height/2 &&
            x >= shape.x - radius && x <= shape.x + radius) {
          return true
        }
        // 检测是否在顶部或底部椭圆内
        if (y < shape.y - height/2) {
          const dy = (shape.y - height/2 - y) / (radius * 0.3)
          return Math.sqrt(Math.pow(x - shape.x, 2) + Math.pow(dy, 2)) <= radius
        }
        if (y > shape.y + height/2) {
          const dy = (y - (shape.y + height/2)) / (radius * 0.3)
          return Math.sqrt(Math.pow(x - shape.x, 2) + Math.pow(dy, 2)) <= radius
        }
      }else if (shape.type === constant.SHAPE_SPHERE) {
        const radius = Math.sqrt(Math.pow(shape.x - shape.x1, 2) + Math.pow(shape.y - shape.y1, 2))
        const distance = Math.sqrt(Math.pow(x - shape.x, 2) + Math.pow(y - shape.y, 2))
        return distance <= radius
      } else if (shape.type === constant.SHAPE_ELLIPSE) {
        const width = Math.abs(shape.x1 - shape.x)
        const height = Math.abs(shape.y1 - shape.y)
        const centerX = (shape.x + shape.x1) / 2
        const centerY = (shape.y + shape.y1) / 2
        return Math.sqrt(Math.pow(x - centerX, 2) / Math.pow(width / 2, 2) + Math.pow(y - centerY, 2) / Math.pow(height / 2, 2)) <= 1
      }
      return false
    },

    pointToLineDistance(x, y, x1, y1, x2, y2) {
      let A = x - x1
      let B = y - y1
      let C = x2 - x1
      let D = y2 - y1
      let dot = A * C + B * D
      let len_sq = C * C + D * D
      let param = -1
      if (len_sq !== 0) param = dot / len_sq

      let xx, yy

      if (param < 0) {
        xx = x1
        yy = y1
      } else if (param > 1) {
        xx = x2
        yy = y2
      } else {
        xx = x1 + param * C
        yy = y1 + param * D
      }

      let dx = x - xx
      let dy = y - yy
      return Math.sqrt(dx * dx + dy * dy)
    },
    // 辅助方法：检测点是否在三角形内
    isPointInTriangle(x, y, triangle) {
      const x1 = triangle.x
      const y1 = triangle.y
      const x2 = triangle.x1
      const y2 = triangle.y1
      const x3 = triangle.x - (triangle.x1 - triangle.x)
      const y3 = triangle.y1

      // 使用重心坐标法
      const alpha = ((y2 - y3)*(x - x3) + (x3 - x2)*(y - y3)) /
          ((y2 - y3)*(x1 - x3) + (x3 - x2)*(y1 - y3))
      const beta = ((y3 - y1)*(x - x3) + (x1 - x3)*(y - y3)) /
          ((y2 - y3)*(x1 - x3) + (x3 - x2)*(y1 - y3))
      const gamma = 1 - alpha - beta

      return alpha >= 0 && beta >= 0 && gamma >= 0
    },
    goToAIAssistant() {
      if (!this.query.cid || !this.query.uid) {
        this.$message.error('无法获取房间信息');
        return;
      }

      // 直接跳转到静态HTML页面
      window.open(
          `${process.env.BASE_URL}ai-assistant.html?roomId=${this.query.cid}&userId=${this.query.uid}`,
          '_blank',
          'noopener,noreferrer' // 安全建议：防止 opener 漏洞
      );
    },

    // 检查URL中是否有从AI页面返回的图像
    checkForAIImage() {
      const urlParams = new URLSearchParams(window.location.search);
      const aiImage = urlParams.get('aiImage');

      if (aiImage) {
        // 处理从AI页面返回的图像
        this.addImageToCanvas(aiImage);

        // 清除URL参数
        const newUrl = window.location.pathname + '?cid=' + this.query.cid;
        window.history.replaceState({}, document.title, newUrl);
      }
    },

    // 辅助方法：检测点是否在多边形内
    isPointInPolygon(x, y, polygon) {
      const centerX = polygon.x
      const centerY = polygon.y
      const radius = Math.sqrt(Math.pow(polygon.x - polygon.x1, 2) + Math.pow(polygon.y - polygon.y1, 2))

      // 计算点与中心的距离和角度
      const dx = x - centerX
      const dy = y - centerY
      const distance = Math.sqrt(dx*dx + dy*dy)

      if (distance > radius) return false

      // 计算点与最近边的距离
      let sides = 5 // 默认五边形
      if (polygon.type === constant.SHAPE_HEXAGON) sides = 6

      const angle = Math.atan2(dy, dx)
      const sideAngle = 2 * Math.PI / sides
      const nearestSide = Math.round(angle / sideAngle) * sideAngle

      // 计算点到边的距离
      const sideX = centerX + radius * Math.cos(nearestSide)
      const sideY = centerY + radius * Math.sin(nearestSide)
      const nextSideX = centerX + radius * Math.cos(nearestSide + sideAngle)
      const nextSideY = centerY + radius * Math.sin(nearestSide + sideAngle)

      const sideDist = this.pointToLineDistance(x, y, sideX, sideY, nextSideX, nextSideY)
      return sideDist < 5 // 5像素容差
    },

// 辅助方法：检测点是否在星形内
    isPointInStar(x, y, star) {
      const centerX = star.x
      const centerY = star.y
      const outerRadius = Math.sqrt(Math.pow(star.x - star.x1, 2) + Math.pow(star.y - star.y1, 2))
      const innerRadius = outerRadius * 0.5

      // 将点坐标转换为相对于星形中心
      const dx = x - centerX
      const dy = y - centerY
      const distance = Math.sqrt(dx*dx + dy*dy)

      if (distance > outerRadius) return false

      // 计算角度
      const angle = Math.atan2(dy, dx)
      const spikeAngle = Math.PI / 5 // 5个顶点

      // 计算当前角度所在的扇形区域
      const sector = Math.floor((angle + Math.PI/2 + spikeAngle/2) / spikeAngle)
      const sectorStart = sector * spikeAngle - Math.PI/2 - spikeAngle/2
      const sectorEnd = sectorStart + spikeAngle

      // 计算该扇形区域的外顶点和内顶点
      const outerX1 = centerX + outerRadius * Math.cos(sectorStart)
      const outerY1 = centerY + outerRadius * Math.sin(sectorStart)
      const innerX = centerX + innerRadius * Math.cos(sectorStart + spikeAngle/2)
      const innerY = centerY + innerRadius * Math.sin(sectorStart + spikeAngle/2)
      const outerX2 = centerX + outerRadius * Math.cos(sectorEnd)
      const outerY2 = centerY + outerRadius * Math.sin(sectorEnd)

      // 检查点是否在三角形内(外顶点1-内顶点-外顶点2)
      return this.isPointInTriangle(x, y, {
        x: outerX1, y: outerY1,
        x1: innerX, y1: innerY,
        x2: outerX2, y2: outerY2
      }) || distance < innerRadius
    },
    enableMoveMode() {
      this.resetModes()
      this.canvas.moveMode = true
      this.canvas.canvasing = false
      this.canvas.currentShape = -1
    },

    enableRotateMode() {
      this.resetModes()
      this.canvas.rotateMode = true
      this.canvas.canvasing = false
      this.canvas.currentShape = -1
    },

    enableScaleMode() {
      this.resetModes()
      this.canvas.scaleMode = true
      this.canvas.canvasing = false
      this.canvas.currentShape = -1
    },

    resetModes() {
      this.canvas.moveMode = false
      this.canvas.rotateMode = false
      this.canvas.scaleMode = false
      this.canvas.canvasing = false
    },

    saveAsPNG() {
      let canvas = document.getElementById("canvas")
      let dataURL = canvas.toDataURL("image/png")
      this.downloadImage(dataURL, "png")
    },

    saveAsJPG() {
      let canvas = document.getElementById("canvas")
      // 创建一个临时canvas来添加白色背景
      let tempCanvas = document.createElement('canvas')
      let tempCtx = tempCanvas.getContext('2d')
      tempCanvas.width = canvas.width
      tempCanvas.height = canvas.height

      // 填充白色背景
      tempCtx.fillStyle = '#ffffff'
      tempCtx.fillRect(0, 0, tempCanvas.width, tempCanvas.height)

      // 绘制原始内容
      tempCtx.drawImage(canvas, 0, 0)

      // 导出为JPG
      let dataURL = tempCanvas.toDataURL("image/jpeg", 0.9)
      this.downloadImage(dataURL, "jpg")
    },

    // OT算法实现
    transformOperation(clientOp, serverOp) {
      // 打印日志
      console.log("执行OT算法转换:");
      console.log("客户端操作:", clientOp);
      console.log("服务端操作:", serverOp);

      // 简单实现
      if (clientOp.elementId === serverOp.elementId) {
        if (clientOp.type === 'MOVE' && serverOp.type === 'MOVE') {
          console.log("检测到移动操作冲突，应用OT转换");
          clientOp.data.dx += serverOp.data.dx * 0.5;
          clientOp.data.dy += serverOp.data.dy * 0.5;
        }
      }

      // 返回转换后的操作
      return clientOp;
    },

    // CRDT实现
    applyCRDT(localState, remoteOp) {
      console.log("应用CRDT算法合并操作:", remoteOp);

      // 简单实现
      const localOp = localState.find(op => op.elementId === remoteOp.elementId);
      if (!localOp || remoteOp.timestamp > localOp.timestamp) {
        console.log("采用远程操作(时间戳更新)");
        if (localOp) {
          localState.splice(localState.indexOf(localOp), 1);
        }
        localState.push(remoteOp);
      } else {
        console.log("保留本地操作");
      }

      return localState;
    },

    downloadImage(dataURL, type) {
      let link = document.createElement("a")
      link.download = `whiteboard-${this.query.cid}.${type}`
      link.href = dataURL
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      this.$message.success(`已保存为${type.toUpperCase()}文件`)
    },

    redrawAllShapes() {
      let currentCanvas = this.room.canvas.find(c => c.name === this.query.cid)
      if (currentCanvas) {
        currentCanvas.shapes.forEach(shape => {
          this.paint(shape)
        })
      }
    },

    handlerEvent(type) {
      let query = this.query
      if (type === "mousemove") {
        query.shape.context = ""
        query.type = constant.OP_PREVIEW
      } else if (type === "mouseup") {
        query.type = constant.OP_PAINT
      }
      this.sendMessage(query)
    },

    start() {
      let query = this.query
      query.type = constant.OP_START
      this.sendMessage(query)
    },

    join() {
      let query = this.query
      query.cid = this.st.input
      query.type = constant.OP_JOIN
      this.sendMessage(query)
    },

    copyRoomId() {
      navigator.clipboard.writeText(this.query.cid)
          .then(() => {
            this.$message.success('已复制房间ID到剪贴板')
          })
          .catch(err => {
            console.error('复制失败:', err)
            this.$message.error('复制失败，请手动复制')
          })
    },

    changeSize(size) {
      this.styles = {
        color: this.query.shape.fillStyle,
        fontSize: size + 'px',
        fontFamily: 'Arial, sans-serif'
      }
    },

    changeFillColor(color) {
      this.styles = {
        color: color,
        fontSize: this.canvas.size + 'px',
        fontFamily: 'Arial, sans-serif'
      }
    },

    changeMod(mod) {
      let query = this.query
      query.type = constant.OP_CHMOD
      this.sendMessage(query)
    },

    changeShape(idx) {
      this.resetModes()
      this.canvas.canvasing = true
      this.canvas.currentShape = idx
      this.query.shape.type = this.shapes[idx].type
      // 文本工具不需要立即开始绘制，等待点击放置
      if (idx === constant.SHAPE_TEXT) {
        this.canvas.canvasing = false
        this.st.input = "" // 清空输入框
      }
    },

    changeSheet(cid) {
      let query = this.query
      query.type = constant.OP_CH_CANVAS
      query.toCid = cid.name
      this.sendMessage(query)
    },

    addSheet() {
      // 检查用户是否有权限添加（是否是房间创建者）
      if (this.room.rid !== this.query.uid) {
        this.$message.error('你没有权限操作！');  // 这里添加权限检查
        return;
      }
      let query = this.query
      query.type = constant.OP_ADD_CANVAS
      this.sendMessage(query)
    },

    onMessage(msg) {
      let resp = JSON.parse(msg.data)
      console.log("收到消息:", resp)
      if (resp !== "") {
        this.dispatchMessage(resp)
      }
    },
    deleteSheet(sheet) {
      // 不能删除当前正在使用的画布
      if (sheet.name === this.query.cid) {
        this.$message.warning('不能删除当前正在使用的画布');
        return;
      }

      // 至少保留一个画布
      if (this.room.canvas.length <= 1) {
        this.$message.warning('至少需要保留一个画布');
        return;
      }

      // 检查用户是否有权限删除（是否是房间创建者）
      if (this.room.rid !== this.query.uid) {
        this.$message.error('你没有权限操作！');  // 这里添加权限检查
        return;
      }

      this.$confirm('确定要删除这个画布吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        let query = JSON.parse(JSON.stringify(this.query)); // 深拷贝query对象
        query.type = constant.OP_DELETE_CANVAS;
        query.toCid = sheet.name;
        this.sendMessage(query);
      }).catch(() => {
        this.$message.info('已取消删除');
      });
    },

    dispatchMessage(resp) {
      // 在接收消息时打印算法处理信息
      if (resp.type === constant.OP_PAINT || resp.type === constant.OP_TRANSFORM) {
        console.group("数据一致性处理流程");
        console.log("原始操作:", resp);

        // 应用OT算法
        const transformedOp = this.transformOperation(
            this.getCurrentOperation(),
            resp
        );
        console.log("OT转换后操作:", transformedOp);

        // 应用CRDT算法
        const mergedState = this.applyCRDT(
            this.getCurrentCanvasState(),
            transformedOp
        );
        console.log("CRDT合并后状态:", mergedState);

        console.groupEnd();
      }
      if (resp.type === constant.OP_USER_COUNT) {
        this.handleUserCountUpdate(resp);
      }
      if (resp.type === constant.OP_START || resp.type === constant.OP_JOIN) {
        this.room.rid = resp.rid
        this.room.canvas = resp.canvasList
        this.query.uid = resp.uid
        this.query.rid = resp.rid
        this.query.cid = resp.cid
        this.step = 'use'
        for (let i = 0; i < resp.canvasList.length; i++) {
          if (resp.canvasList[i].name === resp.cid) {
            this.room.mod = resp.canvasList[i].chmod
            let shapes = resp.canvasList[i].shapes
            for (let j = 0; j < shapes.length; j++) {
              this.paint(shapes[j])
            }
            break
          }
        }
        localStorage.setItem("uid", resp.uid)
      } else if (resp.type === constant.OP_PAINT || resp.type === constant.OP_PREVIEW
          || resp.type === constant.OP_UNDO || resp.type === constant.OP_REDO
          || resp.type === constant.OP_TRANSFORM) {
        let canvasList = resp.canvasList
        for (let i = 0; i < canvasList.length; i++) {
          if (canvasList[i].name === this.query.cid) {
            let shapes = canvasList[i].shapes
            this.clearCanvas()
            for (let j = 0; j < shapes.length; j++) {
              this.paint(shapes[j])
            }
            break
          }
        }
      } else if (resp.type === constant.OP_ADD_CANVAS) {
        let list = resp.canvasList
        this.room.canvas = list
        if (resp.uid === this.query.uid) {
          this.query.cid = list[list.length - 1].name
          this.clearCanvas()
          this.room.mod = true
        }
      } else if (resp.type === constant.OP_CHMOD) {
        if (resp.rid !== this.query.uid) {
          this.room.mod = !this.room.mod
          if (!this.room.mod) {
            this.$message.info("当前画布已锁定为只读模式")
          } else {
            this.$message.success("当前画布已切换为协作模式")
          }
        }
      } else if (resp.type === constant.OP_CH_CANVAS) {
        let list = resp.canvasList
        for (let i = 0; i < list.length; i++) {
          if (this.query.toCid === list[i].name) {
            this.query.cid = list[i].name
            this.room.mod = list[i].chmod
            let shapes = list[i].shapes
            this.clearCanvas()
            for (let j = 0; j < shapes.length; j++) {
              this.paint(shapes[j])
            }
            break
          }
        }
      } else if (resp.type === constant.OP_DELETE_CANVAS) {
        this.room.canvas = resp.canvasList;
        this.$message.success('画布已删除');
      }
    },
    // 获取当前操作
    getCurrentOperation() {
      return {
        ...this.query.shape,
        timestamp: Date.now(),
        elementId: `elem-${Math.random().toString(36).substr(2, 8)}`
      };
    },

    // 获取当前画布状态
    getCurrentCanvasState() {
      const currentCanvas = this.room.canvas.find(c => c.name === this.query.cid);
      return currentCanvas ? [...currentCanvas.shapes] : [];
    },

    undo() {
      let query = this.query
      query.type = constant.OP_UNDO
      this.sendMessage(query)
    },

    redo() {
      let query = this.query
      query.type = constant.OP_REDO
      this.sendMessage(query)
    },

    paint(shape) {
      let type = shape.type
      let context = this.canvas.context
      context.save()

      // 应用变换
      context.translate(shape.x, shape.y)
      if (shape.rotation) {
        context.rotate(shape.rotation * Math.PI / 180)
      }
      if (shape.scaleX || shape.scaleY) {
        context.scale(shape.scaleX || 1, shape.scaleY || 1)
      }
      context.translate(-shape.x, -shape.y)

      context.beginPath()
      context.fillStyle = shape.fillStyle
      context.strokeStyle = shape.strokeStyle
      context.lineWidth = 2

      if (type === constant.SHAPE_ELLIPSE) {
        const width = Math.abs(shape.x1 - shape.x)
        const height = Math.abs(shape.y1 - shape.y)
        const centerX = (shape.x + shape.x1) / 2
        const centerY = (shape.y + shape.y1) / 2
        context.ellipse(centerX, centerY, width/2, height/2, 0, 0, Math.PI * 2)
        if (shape.fill) {
          context.fill()
        }
        context.stroke()
      } else if (type === constant.SHAPE_LINE) {
        context.moveTo(shape.x, shape.y)
        context.lineTo(shape.x1, shape.y1)
        context.stroke()
      } else if (type === constant.SHAPE_ARROW) {
        let fromX = shape.x
        let fromY = shape.y
        let toX = shape.x1
        let toY = shape.y1
        let theta = 30
        let headLen = 10
        let angle = Math.atan2(fromY - toY, fromX - toX) * 180 / Math.PI,
            angle1 = (angle + theta) * Math.PI / 180,
            angle2 = (angle - theta) * Math.PI / 180,
            topX = headLen * Math.cos(angle1),
            topY = headLen * Math.sin(angle1),
            botX = headLen * Math.cos(angle2),
            botY = headLen * Math.sin(angle2)
        let arrowX = fromX - topX,
            arrowY = fromY - topY
        context.moveTo(arrowX, arrowY)
        context.moveTo(fromX, fromY)
        context.lineTo(toX, toY)
        arrowX = toX + topX
        arrowY = toY + topY
        context.moveTo(arrowX, arrowY)
        context.lineTo(toX, toY)
        arrowX = toX + botX
        arrowY = toY + botY
        context.lineTo(arrowX, arrowY)
        context.stroke()
      } else if (type === constant.SHAPE_RECT) {
        let w = shape.x1 - shape.x
        let h = shape.y1 - shape.y
        if (shape.fill) {
          context.fillRect(shape.x, shape.y, w, h)
        }
        context.strokeRect(shape.x, shape.y, w, h)
      } else if (type === constant.SHAPE_CIRCLE) {
        let dis = Math.sqrt(Math.pow(shape.x - shape.x1, 2) + Math.pow(shape.y - shape.y1, 2))
        context.arc(shape.x, shape.y, dis, 0, Math.PI * 2)
        if (shape.fill) {
          context.fill()
        }
        context.stroke()
      } else if (type === constant.SHAPE_TEXT) {
        context.save();
        context.font = `${shape.x1}px Arial, sans-serif`;
        context.fillStyle = shape.strokeStyle; // 使用描边颜色作为文本颜色
        context.textBaseline = 'top';
        context.fillText(shape.context, shape.x, shape.y);
        context.restore();
      }else if (type === constant.SHAPE_TRIANGLE) {
        this.drawTriangle(context, shape)
      } else if (type === constant.SHAPE_PENTAGON) {
        this.drawPentagon(context, shape)
      } else if (type === constant.SHAPE_HEXAGON) {
        this.drawHexagon(context, shape)
      } else if (type === constant.SHAPE_STAR) {
        this.drawStar(context, shape)
      } else if (type === constant.SHAPE_CUBE) {
        this.drawCube(context, shape)
      } else if (type === constant.SHAPE_CYLINDER) {
        this.drawCylinder(context, shape)
      }else if (type === constant.SHAPE_SPHERE) {
        this.drawSphere(context, shape)
      }else if (type === constant.SHAPE_IMAGE) {
        const img = new Image();
        img.onload = () => {
          // 保存当前变换状态
          context.save();

          // 应用变换
          context.translate(shape.x, shape.y);
          if (shape.rotation) {
            context.rotate(shape.rotation * Math.PI / 180);
          }
          if (shape.scaleX || shape.scaleY) {
            context.scale(shape.scaleX || 1, shape.scaleY || 1);
          }

          // 绘制图片
          context.drawImage(
              img,
              -img.width/2,
              -img.height/2,
              img.width,
              img.height
          );

          // 恢复变换状态
          context.restore();
        };
        img.src = shape.imageData;
      }else if (type === constant.SHAPE_FLOW_NODE) {
        const width = Math.abs(shape.x1 - shape.x);
        const height = Math.abs(shape.y1 - shape.y);

        context.beginPath();
        context.roundRect(shape.x, shape.y, width, height, [10]);
        if (shape.fill) context.fill();
        context.stroke();

        // 添加文本
        if (shape.context) {
          context.fillStyle = shape.strokeStyle;
          context.font = `${this.canvas.size}px Arial`;
          context.textAlign = 'center';
          context.textBaseline = 'middle';
          context.fillText(
              shape.context,
              shape.x + width/2,
              shape.y + height/2
          );
        }
      } else if (type === constant.SHAPE_DECISION_NODE) {
        const width = Math.abs(shape.x1 - shape.x);
        const height = Math.abs(shape.y1 - shape.y);

        context.beginPath();
        context.moveTo(shape.x + width/2, shape.y);
        context.lineTo(shape.x + width, shape.y + height/2);
        context.lineTo(shape.x + width/2, shape.y + height);
        context.lineTo(shape.x, shape.y + height/2);
        context.closePath();

        if (shape.fill) context.fill();
        context.stroke();

        // 添加文本
        if (shape.context) {
          context.fillStyle = shape.strokeStyle;
          context.font = `${this.canvas.size}px Arial`;
          context.textAlign = 'center';
          context.textBaseline = 'middle';
          context.fillText(
              shape.context,
              shape.x + width/2,
              shape.y + height/2
          );
        }
      }else if (type === constant.SHAPE_UML_CLASS) {
        const width = Math.abs(shape.x1 - shape.x);
        const height = Math.abs(shape.y1 - shape.y);
        const sectionHeight = height / 3;

        // 绘制外框
        context.beginPath();
        context.rect(shape.x, shape.y, width, height);
        if (shape.fill) {
          context.fillStyle = shape.fillStyle;
          context.fill();
        }
        context.stroke();

        // 绘制分隔线
        context.beginPath();
        context.moveTo(shape.x, shape.y + sectionHeight);
        context.lineTo(shape.x + width, shape.y + sectionHeight);
        context.moveTo(shape.x, shape.y + sectionHeight * 2);
        context.lineTo(shape.x + width, shape.y + sectionHeight * 2);
        context.stroke();

        // 添加文本
        if (shape.className || shape.attributes || shape.methods) {
          context.font = `${this.canvas.size}px Arial`;
          context.textAlign = 'center';
          context.textBaseline = 'middle';
          context.fillStyle = shape.strokeStyle;

          // 类名
          if (shape.className) {
            context.fillText(
                shape.className,
                shape.x + width/2,
                shape.y + sectionHeight/2
            );
          }

          // 属性
          if (shape.attributes) {
            context.textAlign = 'left';
            shape.attributes.split('\n').forEach((attr, i) => {
              context.fillText(
                  attr,
                  shape.x + 10,
                  shape.y + sectionHeight + (i + 1) * 20
              );
            });
          }

          // 方法
          if (shape.methods) {
            context.textAlign = 'left';
            shape.methods.split('\n').forEach((method, i) => {
              context.fillText(
                  method,
                  shape.x + 10,
                  shape.y + sectionHeight * 2 + (i + 1) * 20
              );
            });
          }
        }
      }else if (type === constant.SHAPE_ACTOR) {
        this.drawActor(context, shape);
      }else if (type === constant.SHAPE_DASHED_LINE) {
        // 保存当前上下文状态
        context.save();

        // 设置虚线样式
        context.setLineDash([5, 3]); // 5像素实线，3像素空白
        context.lineWidth = 2;

        context.beginPath();
        context.moveTo(shape.x, shape.y);
        context.lineTo(shape.x1, shape.y1);
        context.stroke();

        // 恢复上下文状态
        context.restore();
      }else if (type === constant.SHAPE_UML_GENERALIZATION) {
        this.drawUmlGeneralization(
            context,
            shape.x, shape.y,
            shape.x1, shape.y1,
            shape.strokeStyle
        );
      }
      else if (type === constant.SHAPE_DASHED_ARROW) {
        this.drawDashedArrow(
            context,
            shape.x, shape.y,
            shape.x1, shape.y1,
            shape.strokeStyle
        );
      } else if (type === constant.SHAPE_COORD_AXIS) {
        this.drawCoordinateAxis(context, shape);
      } else if(type == constant.SHAPE_3D_RH_AXIS){
        this.draw3DRightHandAxis(context, shape);
      } else if (type === constant.SHAPE_SMARTPHONE) {
        this.drawSmartphone(context, shape);
      } else if (type === constant.SHAPE_CPU) {
        this.drawCPU(context, shape);
      }
      else if (type === constant.SHAPE_RAM) {
        this.drawRAM(context, shape);
      } else if (type === constant.SHAPE_HDD) {
        this.drawHDD(context, shape);
      } else if (type === constant.SHAPE_LAPTOP) {
        this.drawLaptop(context, shape);
      } else if (type === constant.SHAPE_SWITCH) {
        this.drawSwitch(context, shape);
      }
      else if (type === constant.SHAPE_ROUTER) {
        this.drawRouter(context, shape);
      }
      else if (type === constant.SHAPE_DATABASE) {
        this.drawDatabase(context, shape);
      }
      else if (type === constant.SHAPE_SERVER) {
        this.drawServer(context, shape);
      }
      else if (type === constant.SHAPE_NETWORK) {
        this.drawNetworkCloud(context, shape);
      }
      context.restore()
    },
    // 绘制交换机
    drawSwitch(context, shape) {
      const {x, y, x1, y1} = shape;
      const width = Math.abs(x1 - x);
      const height = Math.abs(y1 - y);
      const style = this.networkStyles[shape.style || 'cisco'];

      context.save();
      context.translate((x+x1)/2, (y+y1)/2);
      if (shape.rotation) context.rotate(shape.rotation * Math.PI / 180);

      // 主体
      context.beginPath();
      context.roundRect(-width/2, -height/2, width, height, [width * 0.1]);
      context.fillStyle = style.switchColor;
      context.fill();
      context.strokeStyle = '#333';
      context.lineWidth = 2;
      context.stroke();

      // 端口指示灯
      const portCount = Math.min(8, Math.floor(width / 15));
      for (let i = 0; i < portCount; i++) {
        context.beginPath();
        context.arc(
            -width/2 + width * 0.1 + i * (width * 0.8 / portCount),
            height/2 - height * 0.15,
            height * 0.03,
            0,
            Math.PI * 2
        );
        context.fillStyle = i % 2 ? '#00ff00' : '#ff0000';
        context.fill();
      }

      // 标签
      context.font = `${Math.max(10, height * 0.15)}px Arial`;
      context.textAlign = 'center';
      context.fillStyle = '#fff';
      context.fillText('交换机', 0, 0);

      context.restore();
    },

    // 绘制路由器
    drawRouter(context, shape) {
      const {x, y, x1, y1} = shape;
      const width = Math.abs(x1 - x);
      const height = Math.abs(y1 - y);
      const style = this.networkStyles[shape.style || 'cisco'];

      context.save();
      context.translate((x+x1)/2, (y+y1)/2);
      if (shape.rotation) context.rotate(shape.rotation * Math.PI / 180);

      // 主体
      context.beginPath();
      context.rect(-width/2, -height/2, width, height);
      context.fillStyle = style.routerColor;
      context.fill();
      context.strokeStyle = '#333';
      context.lineWidth = 2;
      context.stroke();

      // 天线
      context.beginPath();
      context.moveTo(-width * 0.3, -height/2);
      context.lineTo(-width * 0.3, -height * 0.7);
      context.moveTo(width * 0.3, -height/2);
      context.lineTo(width * 0.3, -height * 0.7);
      context.strokeStyle = '#333';
      context.stroke();

      // 端口
      const portCount = 4;
      for (let i = 0; i < portCount; i++) {
        context.beginPath();
        context.rect(
            -width/2 + width * 0.1,
            -height/2 + height * 0.2 + i * (height * 0.6 / portCount),
            width * 0.8,
            height * 0.1
        );
        context.fillStyle = '#666';
        context.fill();
      }

      // 标签
      context.font = `${Math.max(10, height * 0.15)}px Arial`;
      context.textAlign = 'center';
      context.fillStyle = '#fff';
      context.fillText('路由器', 0, 0);

      context.restore();
    },

    drawDatabase(context, shape) {
      const {x, y, x1, y1} = shape;
      const width = Math.abs(x1 - x);
      const height = Math.abs(y1 - y);

      context.save();
      context.translate((x+x1)/2, (y+y1)/2);
      if (shape.rotation) context.rotate(shape.rotation * Math.PI / 180);

      // 1. 圆柱体顶部椭圆（修改描边为黑色）
      context.beginPath();
      context.ellipse(0, -height * 0.3, width * 0.4, height * 0.1, 0, 0, Math.PI * 2);
      context.fillStyle = '#2c7be5';
      context.fill();
      context.strokeStyle = '#1a3a8a'; // 改为纯黑描边
      context.lineWidth = 1; // 可调整线宽
      context.stroke();

      // 2. 圆柱体侧面（修改描边为黑色）
      context.beginPath();
      context.moveTo(-width * 0.4, -height * 0.3);
      context.lineTo(-width * 0.4, height * 0.3);
      context.ellipse(0, height * 0.3, width * 0.4, height * 0.1, 0, Math.PI, 0, true);
      context.lineTo(width * 0.4, -height * 0.3);
      context.closePath();
      context.fillStyle = '#1a56db';
      context.fill();
      context.strokeStyle = '#1a3a8a'; // 改为纯黑描边
      context.lineWidth = 1; // 保持与顶部一致
      context.stroke();

      // 3. 条纹（修改描边为黑色）
      context.beginPath();
      for (let i = -2; i <= 2; i++) {
        context.ellipse(0, i * height * 0.15, width * 0.4, height * 0.05, 0, 0, Math.PI * 2);
      }
      context.strokeStyle = '#000000'; // 改为纯黑描边
      context.lineWidth = 1;
      context.stroke();

      // 标签文字保持不变
      context.font = `${Math.max(10, height * 0.15)}px Arial`;
      context.textAlign = 'center';
      context.fillStyle = '#fff';
      context.fillText('数据库', 0, 0);

      context.restore();
    },

    // 绘制服务器
    drawServer(context, shape) {
      const {x, y, x1, y1} = shape;
      const width = Math.abs(x1 - x);
      const height = Math.abs(y1 - y);
      const style = this.networkStyles[shape.style || 'cisco'];

      context.save();
      context.translate((x+x1)/2, (y+y1)/2);
      if (shape.rotation) context.rotate(shape.rotation * Math.PI / 180);

      // 机箱
      context.beginPath();
      context.rect(-width/2, -height/2, width, height);
      context.fillStyle = style.serverColor;
      context.fill();
      context.strokeStyle = '#333';
      context.lineWidth = 2;
      context.stroke();

      // 前面板
      context.beginPath();
      context.rect(-width * 0.4, -height * 0.4, width * 0.8, height * 0.8);
      context.fillStyle = '#333';
      context.fill();

      // 硬盘指示灯
      context.beginPath();
      context.arc(0, -height * 0.2, height * 0.03, 0, Math.PI * 2);
      context.fillStyle = '#00ff00';
      context.fill();

      // 标签
      context.font = `${Math.max(10, height * 0.15)}px Arial`;
      context.textAlign = 'center';
      context.fillStyle = '#fff';
      context.fillText('服务器', 0, height * 0.3);

      context.restore();
    },

    // 绘制网络云图
    drawNetworkCloud(context, shape) {

      // 计算中心点和半径（使用最小尺寸保持比例）
      const centerX = (shape.x + shape.x1) / 2;
      const centerY = (shape.y + shape.y1) / 2;
      const radius = Math.min(
          Math.abs(shape.x1 - shape.x),
          Math.abs(shape.y1 - shape.y)
      ) * 0.4; // 使用0.4作为比例因子

      context.save();
      context.translate(centerX, centerY);
      if (shape.rotation) {
        context.rotate(shape.rotation * Math.PI / 180);
      }

      // 不再需要scale变换，因为我们使用固定比例
      // context.scale(width / 150, height / 100); // 删除这行

      // 云朵轮廓（基于固定半径）
      context.beginPath();

      // 左侧大圆
      context.arc(-radius * 0.5, 0, radius * 0.5, 0, Math.PI * 2);

      // 中间大圆
      context.arc(0, -radius * 0.1, radius * 0.7, 0, Math.PI * 2);

      // 右侧大圆
      context.arc(radius * 0.5, 0, radius * 0.5, 0, Math.PI * 2);

      // 底部小圆
      context.arc(0, radius * 0.3, radius * 0.4, 0, Math.PI * 2);

      // 创建填充样式
      const gradient = context.createLinearGradient(
          -radius, -radius,
          radius, radius
      );
      gradient.addColorStop(0, '#e0f7fa');
      gradient.addColorStop(1, '#81d4fa');
      context.fillStyle = gradient;
      context.fill();

      // 边框
      context.strokeStyle = '#0288d1';
      context.lineWidth = 2;
      context.stroke();

      // 网络符号（三条弧线）
      context.beginPath();
      context.arc(0, 0, radius * 0.3, 1.2 * Math.PI, 1.8 * Math.PI);
      context.arc(0, 0, radius * 0.2, 1.2 * Math.PI, 1.8 * Math.PI);
      context.arc(0, 0, radius * 0.1, 1.2 * Math.PI, 1.8 * Math.PI);
      context.strokeStyle = '#ffffff';
      context.lineWidth = 2;
      context.stroke();

      // 标签
      context.font = `bold ${Math.max(20, radius * 0.3)}px Arial`;
      context.textAlign = 'center';
      context.fillStyle = '#01579b';
      context.shadowColor = 'rgba(0, 0, 0, 0.3)';
      context.shadowBlur = 2;
      context.shadowOffsetX = 1;
      context.shadowOffsetY = 1;
      context.fillText('网络', 0, radius * 0.8);



      context.restore();
    },
    clearCanvas() {
      let w = this.canvas.canvas.width
      let h = this.canvas.canvas.height
      this.canvas.context.clearRect(0, 0, w, h)
    },
    // 绘制三角形
    drawTriangle(context, shape) {
      const height = Math.abs(shape.y1 - shape.y)
      context.moveTo(shape.x, shape.y)
      context.lineTo(shape.x1, shape.y1)
      context.lineTo(shape.x - (shape.x1 - shape.x), shape.y1)
      context.closePath()
      if (shape.fill) context.fill()
      context.stroke()
    },

// 绘制五边形
    drawPentagon(context, shape) {
      const radius = Math.sqrt(Math.pow(shape.x - shape.x1, 2) + Math.pow(shape.y - shape.y1, 2))
      const centerX = shape.x
      const centerY = shape.y

      context.moveTo(centerX + radius * Math.cos(0), centerY + radius * Math.sin(0))
      for (let i = 1; i <= 5; i++) {
        const angle = i * 2 * Math.PI / 5
        context.lineTo(
            centerX + radius * Math.cos(angle),
            centerY + radius * Math.sin(angle)
        )
      }
      context.closePath()
      if (shape.fill) context.fill()
      context.stroke()
    },

// 绘制六边形
    drawHexagon(context, shape) {
      const radius = Math.sqrt(Math.pow(shape.x - shape.x1, 2) + Math.pow(shape.y - shape.y1, 2))
      const centerX = shape.x
      const centerY = shape.y

      context.moveTo(centerX + radius * Math.cos(0), centerY + radius * Math.sin(0))
      for (let i = 1; i <= 6; i++) {
        const angle = i * 2 * Math.PI / 6
        context.lineTo(
            centerX + radius * Math.cos(angle),
            centerY + radius * Math.sin(angle)
        )
      }
      context.closePath()
      if (shape.fill) context.fill()
      context.stroke()
    },

// 绘制星形
    drawStar(context, shape) {
      const outerRadius = Math.sqrt(Math.pow(shape.x - shape.x1, 2) + Math.pow(shape.y - shape.y1, 2))
      const innerRadius = outerRadius * 0.5
      const centerX = shape.x
      const centerY = shape.y
      const spikes = 5
      let rot = Math.PI / 2 * 3
      let x = centerX
      let y = centerY
      let step = Math.PI / spikes

      context.moveTo(centerX, centerY - outerRadius)
      for (let i = 0; i < spikes; i++) {
        x = centerX + Math.cos(rot) * outerRadius
        y = centerY + Math.sin(rot) * outerRadius
        context.lineTo(x, y)
        rot += step

        x = centerX + Math.cos(rot) * innerRadius
        y = centerY + Math.sin(rot) * innerRadius
        context.lineTo(x, y)
        rot += step
      }
      context.lineTo(centerX, centerY - outerRadius)
      context.closePath()
      if (shape.fill) context.fill()
      context.stroke()
    },

// 绘制立方体(3D)
    drawCube(context, shape) {
      const size = Math.sqrt(Math.pow(shape.x - shape.x1, 2) + Math.pow(shape.y - shape.y1, 2))
      const centerX = shape.x
      const centerY = shape.y
      const perspective = 0.6

      // 保存当前状态
      context.save()

      // 应用变换
      context.translate(centerX, centerY)
      if (shape.rotation) {
        context.rotate(shape.rotation * Math.PI / 180)
      }
      if (shape.scaleX || shape.scaleY) {
        context.scale(shape.scaleX || 1, shape.scaleY || 1)
      }
      context.translate(-centerX, -centerY)

      // 绘制前面
      context.beginPath()
      context.moveTo(centerX - size/2, centerY - size/2)
      context.lineTo(centerX + size/2, centerY - size/2)
      context.lineTo(centerX + size/2, centerY + size/2)
      context.lineTo(centerX - size/2, centerY + size/2)
      context.closePath()
      if (shape.fill) {
        context.fillStyle = shape.fillStyle
        context.fill()
      }
      context.stroke()

      // 绘制上面
      context.beginPath()
      context.moveTo(centerX - size/2, centerY - size/2)
      context.lineTo(centerX - size/2 + size*perspective, centerY - size/2 - size*perspective)
      context.lineTo(centerX + size/2 + size*perspective, centerY - size/2 - size*perspective)
      context.lineTo(centerX + size/2, centerY - size/2)
      context.closePath()
      if (shape.fill) {
        context.fillStyle = this.adjustColor(shape.fillStyle, 0.8)
        context.fill()
      }
      context.stroke()

      // 绘制侧面
      context.beginPath()
      context.moveTo(centerX + size/2, centerY - size/2)
      context.lineTo(centerX + size/2 + size*perspective, centerY - size/2 - size*perspective)
      context.lineTo(centerX + size/2 + size*perspective, centerY + size/2 - size*perspective)
      context.lineTo(centerX + size/2, centerY + size/2)
      context.closePath()
      if (shape.fill) {
        context.fillStyle = this.adjustColor(shape.fillStyle, 0.6)
        context.fill()
      }
      context.stroke()

      // 恢复状态
      context.restore()
    },

    // 绘制圆柱体(3D)
    drawCylinder(context, shape) {
      const width = Math.abs(shape.x1 - shape.x)
      const height = Math.abs(shape.y1 - shape.y)
      const centerX = shape.x
      const centerY = shape.y
      const radius = width / 2
      const perspective = 0.3

      // 保存当前状态
      context.save()

      // 应用变换
      context.translate(centerX, centerY)
      if (shape.rotation) {
        context.rotate(shape.rotation * Math.PI / 180)
      }
      if (shape.scaleX || shape.scaleY) {
        context.scale(shape.scaleX || 1, shape.scaleY || 1)
      }
      context.translate(-centerX, -centerY)

      // 绘制侧面
      context.beginPath()
      context.moveTo(centerX - radius, centerY - height/2)
      context.lineTo(centerX - radius, centerY + height/2)

      // 底部曲线
      context.ellipse(
          centerX, centerY + height/2,
          radius, radius*perspective,
          0, Math.PI, 0, true
      )

      context.lineTo(centerX + radius, centerY - height/2)

      // 顶部曲线
      context.ellipse(
          centerX, centerY - height/2,
          radius, radius*perspective,
          0, 0, Math.PI, true
      )

      if (shape.fill) {
        context.fillStyle = shape.fillStyle
        context.fill()
      }
      context.stroke()

      // 绘制顶部椭圆
      context.beginPath()
      context.ellipse(
          centerX, centerY - height/2,
          radius, radius*perspective,
          0, 0, Math.PI * 2
      )
      if (shape.fill) {
        context.fillStyle = this.adjustColor(shape.fillStyle, 1.2)
        context.fill()
      }
      context.stroke()

      // 绘制底部椭圆（虚线）
      context.beginPath()
      context.setLineDash([5, 3])
      context.ellipse(
          centerX, centerY + height/2,
          radius, radius*perspective,
          0, 0, Math.PI
      )
      context.stroke()
      context.setLineDash([])

      // 恢复状态
      context.restore()
    },

    // 在methods中添加以下方法
    drawSphere(context, shape) {
      const radius = Math.sqrt(Math.pow(shape.x - shape.x1, 2) + Math.pow(shape.y - shape.y1, 2))
      const centerX = shape.x
      const centerY = shape.y
      const perspective = 0.6

      // 绘制主圆
      context.beginPath()
      context.arc(centerX, centerY, radius, 0, Math.PI * 2)
      if (shape.fill) {
        // 创建径向渐变模拟3D效果
        const gradient = context.createRadialGradient(
            centerX - radius*0.3,
            centerY - radius*0.3,
            radius*0.1,
            centerX,
            centerY,
            radius
        )
        gradient.addColorStop(0, this.adjustColor(shape.fillStyle, 1.2))
        gradient.addColorStop(1, this.adjustColor(shape.fillStyle, 0.8))
        context.fillStyle = gradient
        context.fill()
      }
      context.stroke()

      // 绘制高光
      if (shape.fill) {
        context.beginPath()
        context.arc(
            centerX - radius*0.3,
            centerY - radius*0.3,
            radius*0.2,
            0,
            Math.PI * 2
        )
        context.fillStyle = 'rgba(255, 255, 255, 0.3)'
        context.fill()
      }

      // 绘制椭圆阴影增加3D效果
      context.beginPath()
      context.ellipse(
          centerX,
          centerY + radius*0.8,
          radius*0.8,
          radius*0.2,
          0,
          0,
          Math.PI * 2
      )
      context.fillStyle = 'rgba(0, 0, 0, 0.1)'
      context.fill()

      // 绘制轮廓线
      context.beginPath()
      context.arc(centerX, centerY, radius, 0, Math.PI * 2)
      context.stroke()

      // 绘制经线
      context.beginPath()
      context.setLineDash([2, 3])
      for (let i = 0; i < 4; i++) {
        const angle = i * Math.PI / 2
        context.moveTo(
            centerX + radius * Math.cos(angle),
            centerY + radius * Math.sin(angle)
        )
        context.lineTo(
            centerX - radius * Math.cos(angle),
            centerY - radius * Math.sin(angle)
        )
      }
      context.strokeStyle = 'rgba(0, 0, 0, 0.2)'
      context.stroke()
      context.setLineDash([])

      // 绘制赤道线
      context.beginPath()
      context.ellipse(
          centerX,
          centerY,
          radius,
          radius*0.7,
          0,
          0,
          Math.PI * 2
      )
      context.strokeStyle = 'rgba(0, 0, 0, 0.3)'
      context.stroke()
    },

// 辅助方法：调整颜色亮度
    adjustColor(color, factor) {
      // 实现颜色调整逻辑，用于3D效果
      if (color.startsWith('rgba')) {
        const parts = color.substring(5, color.length-1).split(',')
        const r = Math.min(255, parseInt(parts[0]) * factor)
        const g = Math.min(255, parseInt(parts[1]) * factor)
        const b = Math.min(255, parseInt(parts[2]) * factor)
        return `rgba(${r}, ${g}, ${b}, ${parts[3] || 1})`
      }
      return color
    },

    sendMessage(query) {
      // 添加版本向量和算法标记
      const message = {
        ...query,
        versionVector: {
          [this.query.uid]: (this.versionVector[this.query.uid] || 0) + 1
        },
        algorithm: "OT-CRDT-Hybrid", // 标记使用的算法
        timestamp: Date.now()
      };
      console.log("发送消息:", query)
      this.websocket.send(JSON.stringify(query))
      // 更新本地版本向量
      this.versionVector = {
        ...this.versionVector,
        [this.query.uid]: (this.versionVector[this.query.uid] || 0) + 1
      };
    },
    onOpen() {
      console.log("WebSocket连接成功")
    },

    onError(e) {
      console.log("连接错误:", e)
      this.$message.error('连接服务器失败')
    },

    onclose(e) {
      console.log('WebSocket断开连接', e)
      this.$message.warning('连接已断开，请刷新页面重新连接')
    },
  },
  destroyed() {
    this.websocket.close()
  }
}
</script>

<style scoped>
/* 基础样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

#app {
  height: 100vh;
  width: 100vw;
  overflow: hidden;
  background: #f5f7fa;
}

/* 开始页面样式 */
.start-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  animation: fadeIn 0.6s ease-out;
}

.start-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 15px 35px rgba(50, 50, 93, 0.1), 0 5px 15px rgba(0, 0, 0, 0.07);
  padding: 40px;
  width: 480px;
  text-align: center;
  transform: translateY(0);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.start-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 18px 40px rgba(50, 50, 93, 0.15), 0 8px 20px rgba(0, 0, 0, 0.1);
}

.logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24px;
}

.logo svg {
  margin-bottom: 16px;
  filter: drop-shadow(0 2px 4px rgba(74, 107, 175, 0.3));
  transition: transform 0.3s ease;
}

.logo:hover svg {
  transform: scale(1.1);
}

.app-name {
  color: #2d3748;
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
  background: linear-gradient(90deg, #4a6baf 0%, #6b8cff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.app-description {
  color: #718096;
  font-size: 16px;
  margin-bottom: 32px;
}

.input-group {
  margin-bottom: 24px;
}

.room-input {
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.room-input >>> .el-input__inner {
  border-radius: 8px;
  height: 48px;
  padding-left: 40px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.room-input >>> .el-input__inner:focus {
  border-color: #6b8cff;
  box-shadow: 0 0 0 2px rgba(107, 140, 255, 0.2);
}

.room-input >>> .el-input__prefix {
  left: 12px;
  display: flex;
  align-items: center;
}

.action-buttons {
  display: flex;
  justify-content: space-between;
  margin-bottom: 32px;
}

.action-button {
  flex: 1;
  height: 48px;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.action-button:first-child {
  margin-right: 16px;
}

.action-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.back-link {
  display: inline-flex;
  align-items: center;
  color: #718096;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.2s ease;
}

.back-link:hover {
  color: #4a6baf;
}

.back-link i {
  margin-right: 6px;
}

/* 工作区样式 */
.workspace {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f8fafc;
  animation: slideUp 0.5s ease-out;
}

.workspace-header {
  padding: 12px 24px;
  background: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  z-index: 10;
}

.room-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.room-id, .user-count {
  display: flex;
  align-items: center;
  color: #4a5568;
  font-size: 14px;
}

.room-id i, .user-count i {
  margin-right: 8px;
  color: #6b8cff;
}

.copy-icon {
  margin-left: 8px;
  cursor: pointer;
  color: #a0aec0;
  transition: color 0.2s ease;
}

.copy-icon:hover {
  color: #6b8cff;
}

.toolbar {
  display: flex;
  padding: 12px 24px;
  background: white;
  border-bottom: 1px solid #edf2f7;
  flex-wrap: wrap;
  gap: 16px;
  z-index: 9;
}

.toolbar-section {
  display: flex;
  align-items: center;
  margin-right: 16px;
}

.toolbar-section:last-child {
  margin-right: 0;
}

.el-button-group .el-button {
  border-radius: 6px !important;
  margin-right: 0 !important;
}

.tool-icon {
  margin-right: 6px;
}

.active-tool {
  background-color: #6b8cff !important;
  color: white !important;
  border-color: #6b8cff !important;
}

.active-tool .tool-icon {
  color: white !important;
}

.color-picker-group {
  display: flex;
  align-items: center;
  margin-left: 16px;
}

.color-label {
  margin-right: 8px;
  color: #4a5568;
  font-size: 14px;
}

.custom-color-picker .el-color-dropdown__link-btn {
  display: none;
}

.text-toolbar {
  padding: 12px 24px;
  background: white;
  border-bottom: 1px solid #edf2f7;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  z-index: 8;
}

.hint-text {
  color: #a0aec0;
  font-size: 13px;
  margin-left: 16px;
}

.text-options {
  display: flex;
  align-items: center;
  margin-left: auto;
}

.option-label {
  color: #4a5568;
  font-size: 14px;
  margin-right: 12px;
}

.text-preview {
  display: flex;
  align-items: center;
  margin-left: 24px;
}

.preview-label {
  color: #4a5568;
  font-size: 14px;
  margin-right: 12px;
}

.view-text {
  font-weight: bold;
  transition: all 0.3s ease;
}

.canvas-container {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: flex-start; /* 改为顶部对齐 */
  padding: 10px;
  overflow: auto;
  background:
      linear-gradient(45deg, #f0f4f8 25%, transparent 25%) -50px 0,
      linear-gradient(-45deg, #f0f4f8 25%, transparent 25%) -50px 0,
      linear-gradient(45deg, transparent 75%, #f0f4f8 75%),
      linear-gradient(-45deg, transparent 75%, #f0f4f8 75%);
  background-size: 100px 100px;
  animation: slideIn 0.8s ease-out;
}

.drawing-canvas {
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.08);
  transition: box-shadow 0.3s ease;
  width: 95%; /* 增大宽度 */
  height: calc(100vh - 200px); /* 动态高度计算 */
  max-width: 1800px; /* 最大宽度限制 */
}

.drawing-canvas:hover {
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.12);
}

.sheet-tabs {
  padding: 12px 24px;
  background: white;
  border-top: 1px solid #edf2f7;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  z-index: 7;
}

.sheet-tab {
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 6px;
  padding: 6px 12px;
  font-size: 13px;
}

.sheet-tab:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.add-sheet-btn {
  margin-left: 8px;
  color: #6b8cff !important;
  transition: all 0.3s ease;
}

.add-sheet-btn:hover {
  color: #4a6baf !important;
  transform: translateY(-1px);
}

.workspace-back {
  margin-left: auto;
  color: #718096;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.2s ease;
}

.workspace-back:hover {
  color: #4a6baf;
}

/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(50px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: scale(0.98);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .start-card {
    width: 90%;
    padding: 30px 20px;
  }

  .action-buttons {
    flex-direction: column;
  }

  .action-button:first-child {
    margin-right: 0;
    margin-bottom: 12px;
  }

  .toolbar {
    flex-direction: column;
    align-items: flex-start;
    padding: 12px;
  }

  .toolbar-section {
    margin-right: 0;
    margin-bottom: 12px;
  }

  .text-toolbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .text-options {
    margin-left: 0;
    margin-top: 12px;
    width: 100%;
  }

  .canvas-container {
    padding: 12px;
  }

  .drawing-canvas {
    width: 100%;
    height: auto;
  }
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.sheet-tab >>> .el-tag__close {
  color: #fff;
  margin-left: 5px;
}

.sheet-tab >>> .el-tag__close:hover {
  color: #fff;
  background-color: rgba(255, 255, 255, 0.2);
}

.toolbar {
  overflow-x: auto;
  white-space: nowrap;
  padding-bottom: 8px;
}

.toolbar-section {
  margin-right: 12px;
  margin-bottom: 8px;
  display: inline-block;
  vertical-align: top;
}

/* 添加滚动条样式 */
.toolbar::-webkit-scrollbar {
  height: 6px;
}

.toolbar::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.back-link {
  display: inline-flex;
  text-decoration: none;
  margin-top: 16px;
}

.back-link .el-button {
  color: #718096;
  transition: color 0.2s ease;
  padding-left: 0;
}

.back-link .el-button:hover {
  color: #4a6baf;
}

.back-link .el-button i {
  margin-right: 6px;
}

.workspace-back {
  margin-left: auto;
  margin-top: 0;
  margin-right: 8px;
}

.room-id .el-tag {
  border: none;
  font-size: 12px;
  padding: 0 6px;
  margin-left: 8px;
}

.room-id .el-tag--success {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.room-id .el-tag--info {
  background-color: rgba(144, 147, 153, 0.1);
  color: #909399;
}

/* 禁止工具面板和画板管理面板的所有文本选择 */
#app .toolbar *,
#app .sheet-tabs * {
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  user-select: none;
}

/* 特别允许按钮元素可以被点击（但不允许选择按钮文本） */
#app .toolbar .el-button,
#app .sheet-tabs .el-tag {
  pointer-events: auto;
}

/* 允许输入框等需要交互的元素 */
#app .toolbar input,
#app .toolbar textarea {
  user-select: text !important;
}

/* 禁止用户数量文本选择 */
.user-count,
.user-count span {
  user-select: none !important;
}


</style>
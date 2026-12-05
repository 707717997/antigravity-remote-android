(function () {
  if (window.__agZhPatchedV3) return;
  window.__agZhPatchedV3 = true;

  window.__agClosedShadows = window.__agClosedShadows || [];
  try {
    var origAttach = Element.prototype.attachShadow;
    if (origAttach && !origAttach.__agWrapped) {
      var wrapped = function (init) {
        var r = origAttach.call(this, init);
        try { window.__agClosedShadows.push(r); } catch (e) {}
        return r;
      };
      wrapped.__agWrapped = true;
      Element.prototype.attachShadow = wrapped;
    }
  } catch (e) {}

  var RAW_DICT = {
    "New Conversation": "新建对话",
    "New conversation": "新建对话",
    "New Chat": "新建对话",
    "New chat": "新建对话",
    "Conversations": "对话列表",
    "Recent": "最近",
    "Pinned": "已置顶",
    "Starred": "已星标",
    "Archived": "已归档",
    "Archive": "归档",
    "Unarchive": "取消归档",
    "Projects": "项目",
    "Workspaces": "工作区",
    "Workspace": "工作区",
    "Scheduled Tasks": "定时任务",
    "Automations": "自动化任务",
    "Skills & Customizations": "技能与自定义",
    "Skills": "技能",
    "Rules": "规则",
    "Plugins": "插件",
    "Plugins Manager": "插件管理",
    "Marketplace": "应用市场",
    "MCP Servers": "MCP 服务",
    "Sidecars": "辅助服务",
    "Settings": "设置",
    "Preferences": "偏好设置",
    "General": "常规",
    "Application": "应用程序",
    "App Settings": "应用设置",
    "Appearance": "外观",
    "Shortcuts": "快捷键",
    "Keyboard Shortcuts": "快捷键",
    "Theme": "主题",
    "Theme Mode": "主题模式",
    "Light": "浅色",
    "Light mode": "浅色模式",
    "Dark": "深色",
    "Dark mode": "深色模式",
    "System": "跟随系统",
    "Notifications": "通知",
    "Models": "模型与额度",
    "Model": "模型",
    "Model Selection": "模型选择",
    "Model Quota": "模型额度",
    "Quota": "额度",
    "Quotas": "额度",
    "Remaining": "剩余额度",
    "Used": "已用",
    "Available": "可用",
    "Limit": "限额",
    "Rate limit": "速率限制",
    "Credits": "积分额度",
    "Subscription": "订阅方案",
    "Plan": "计划",
    "Context window": "上下文窗口",
    "Browser": "浏览器",
    "Give Feedback": "意见反馈",
    "Feedback": "意见反馈",
    "Send Feedback": "发送反馈",
    "Account": "账号",
    "Accounts": "账号",
    "Billing": "账单",
    "Usage": "用量与额度",
    "Help": "帮助",
    "Support": "支持",
    "Documentation": "文档",
    "Changelog": "更新日志",
    "About": "关于",

    "Add Context": "添加上下文",
    "Files": "文件",
    "File": "文件",
    "Folder": "文件夹",
    "Folders": "文件夹",
    "Mentions": "提及 (@)",
    "Actions": "操作",
    "Drive": "云端硬盘",
    "Google Drive": "Google 云端硬盘",
    "Images": "图片",
    "Image": "图片",
    "Camera": "相机",
    "Photo": "照片",
    "Photos": "相册",

    "Remote Control": "远程控制",
    "Enable Remote Control": "开启远程控制",
    "Instances": "设备实例",
    "Devices": "设备",
    "Switch Instance": "切换设备",
    "Connect": "连接",
    "Connected": "已连接",
    "Connecting...": "连接中...",
    "Connecting to instance...": "正在连接到电脑实例...",
    "Instance disconnected": "实例连接已断开",
    "This instance is no longer connected. Pick another one to continue.": "当前电脑实例已断开连接，请选择其他在线实例继续。",
    "Go to Instance Selector": "返回实例选择页",
    "Waiting for connection or Wi-Fi to resume...": "等待网络恢复并自动重连...",
    "Disconnected": "已断开",
    "Reconnect": "重新连接",
    "Online": "在线",
    "Offline": "离线",
    "Idle": "空闲",
    "Running": "运行中",
    "Working": "执行中",
    "Waiting": "等待中",
    "Completed": "已完成",
    "Failed": "失败",
    "Stopped": "已停止",
    "Paused": "已暂停",

    "Subagents": "子智能体",
    "Background Tasks": "后台任务",
    "Artifacts": "产物",
    "Files Changed": "已修改文件",
    "Changed Files": "已修改文件",
    "Review": "审阅",
    "Terminals": "终端",
    "Terminal": "终端",
    "Console": "控制台",
    "Output": "输出",
    "Logs": "日志",
    "Diff": "差异对比",
    "Preview": "预览",
    "Steps": "步骤",
    "Overview": "概览",
    "Details": "详情",
    "History": "历史记录",

    "Permissions": "权限",
    "Permission Grants": "权限授予",
    "Tool Execution Policy": "工具执行策略",
    "Terminal Sandbox": "终端沙盒",
    "Sandbox Mode": "沙盒模式",
    "Internet Access Policy": "网络访问策略",
    "File Access Policy": "文件访问策略",
    "Command Allowlist": "命令白名单",
    "Command Denylist": "命令黑名单",
    "Allow": "允许",
    "Allow Once": "允许一次",
    "Allow Always": "始终允许",
    "Approve": "批准",
    "Accept": "接受",
    "Accept All": "全部接受",
    "Reject": "拒绝",
    "Reject All": "全部拒绝",
    "Deny": "拒绝",
    "Proceed": "继续执行",
    "Skip": "跳过",

    "Sign in": "登录",
    "Sign out": "退出登录",
    "Log in": "登录",
    "Log out": "退出登录",
    "Send": "发送",
    "Submit": "提交",
    "Cancel": "取消",
    "Close": "关闭",
    "Save": "保存",
    "Save Changes": "保存更改",
    "Apply": "应用",
    "Reset": "重置",
    "Delete": "删除",
    "Remove": "移除",
    "Rename": "重命名",
    "Edit": "编辑",
    "Copy": "复制",
    "Copied": "已复制",
    "Paste": "粘贴",
    "Share": "分享",
    "Download": "下载",
    "Upload": "上传",
    "Attach": "添加附件",
    "Search": "搜索",
    "Filter": "筛选",
    "Refresh": "刷新",
    "Reload": "重新加载",
    "Retry": "重试",
    "Stop": "停止",
    "Pause": "暂停",
    "Resume": "继续",
    "Continue": "继续",
    "Back": "返回",
    "Next": "下一步",
    "Done": "完成",
    "Confirm": "确认",
    "OK": "确定",
    "Yes": "是",
    "No": "否",
    "Enable": "启用",
    "Disable": "禁用",
    "Enabled": "已启用",
    "Disabled": "已禁用",
    "Install": "安装",
    "Installed": "已安装",
    "Uninstall": "卸载",
    "Update": "更新",
    "Upgrade": "升级",
    "Learn more": "了解更多",
    "View all": "查看全部",
    "Show more": "展开更多",
    "Show less": "收起",
    "Thinking...": "思考中...",
    "Loading...": "加载中...",
    "just now": "刚刚",
    "No conversations yet": "暂无对话",
    "Ask anything...": "输入任何问题或指令...",
    "Ask anything, @ to mention, / for actions": "输入任何问题，@ 提及文件，/ 调用指令",
    "Type a message...": "输入消息...",

    "Configure the agent's visual theme and display preferences.": "配置智能体的视觉主题与显示偏好。",
    "Chat": "对话",
    "Conversation steps": "对话步骤详情",
    "Choose how much detail is shown during a conversation.": "选择对话过程中展示的详细程度。",
    "Default": "默认",
    "Verbose": "详细",
    "Contrast": "对比度",
    "Strong": "高对比度",
    "Font": "字体",
    "Font size": "字号",
    "Appears larger on mobile": "移动端显示会略大",
    "Conversation width": "对话栏宽度",
    "Compact": "紧凑",
    "Wide": "宽屏",
    "Full width": "全宽",

    "Manage Antigravity app settings.": "管理 Antigravity 应用程序设置。",
    "Prevent sleep": "防止休眠",
    "Prevent the computer from sleeping while the app is running.": "应用运行时阻止电脑进入休眠状态。",
    "Keep in menu bar": "保留在菜单栏",
    "Keep the app accessible from the menu bar and running in the background when all windows are closed.": "关闭所有窗口后，仍保留在状态栏并在后台运行。",
    "These settings can only be changed on the computer running the app, not from a remote session.": "此设置仅可在运行该应用的电脑本机修改，无法在远程会话中更改。",
    "Version": "版本",
    "App version": "应用版本",
    "Check for updates": "检查更新",
    "Auto-check for updates": "自动检查更新",

    "Configure agent execution, queued message delivery, and permissions.": "配置智能体执行策略、排队消息投递与权限。",
    "Interface Layout": "界面布局",
    "Knowledge Work": "知识办公",
    "Simplified interface for research, writing, and everyday tasks.": "精简界面，适合研究、写作与日常办公任务。",
    "Software Engineering": "软件工程",
    "Full interface for coding, developer tools, and managing agents.": "完整界面，适合编程、开发工具与多智能体管理。",
    "Configure what the agent can do in local and remote conversations.": "配置智能体在本地与远程对话中可执行的操作。",
    "This computer": "本机权限",
    "Controls the actions the agent can take. Default and Auto need the terminal sandbox, which isn't available on this host.": "控制智能体可执行的操作。默认与自动模式需要终端沙盒，当前主机暂不支持。",
    "Turbo": "极速模式 (Turbo)",
    "Auto": "自动",
    "Ask": "每次询问",
    "Strict": "严格",
    "Always Proceed": "始终自动执行",
    "Request Review": "请求人工审阅",
    "Proceed in Sandbox": "沙盒内自动执行",
    "Queued messages": "排队消息",
    "Queued message delivery": "排队消息投递",
    "Non-workspace file access": "工作区外文件访问",

    "Sound": "提示音",
    "Desktop notifications": "桌面通知",
    "Push notifications": "推送通知",
    "Notify when agent finishes": "智能体完成任务时通知",
    "Notify when input is needed": "需要人工确认时通知",
    "Notify on task completion": "任务完成时发送通知",
    "Default model": "默认模型",
    "Manage available models": "管理可用模型",
    "Manage models and view quota": "管理可用模型与查看额度",
    "Browser Allowlist": "浏览器允许域名列表",
    "Browser automation": "浏览器自动化",
    "Report a bug": "反馈问题",
    "Feature request": "功能建议",
    "System default": "跟随系统默认",
    "High": "高",
    "Medium": "中",
    "Low": "低"
  };

  var DICT_LOWER = {};
  Object.keys(RAW_DICT).forEach(function (k) {
    DICT_LOWER[k.toLowerCase()] = RAW_DICT[k];
  });

  var SKIP_TAGS = {
    SCRIPT: 1, STYLE: 1, NOSCRIPT: 1, CODE: 1, PRE: 1, TEXTAREA: 1, SVG: 1
  };

  function lookup(text) {
    if (!text) return null;
    var trimmed = text.replace(/\s+/g, " ").trim();
    if (!trimmed || trimmed.length > 260) return null;
    if (RAW_DICT[trimmed]) return RAW_DICT[trimmed];
    var low = trimmed.toLowerCase();
    if (DICT_LOWER[low]) return DICT_LOWER[low];
    var m;
    if ((m = /^(\d+)\s+files?\s+changed$/i.exec(trimmed))) return "已修改 " + m[1] + " 个文件";
    if ((m = /^(\d+)s\s+ago$/i.exec(trimmed))) return m[1] + " 秒前";
    if ((m = /^(\d+)m\s+ago$/i.exec(trimmed))) return m[1] + " 分钟前";
    if ((m = /^(\d+)h\s+ago$/i.exec(trimmed))) return m[1] + " 小时前";
    if ((m = /^(\d+)d\s+ago$/i.exec(trimmed))) return m[1] + " 天前";
    if ((m = /^Resets?\s+in\s+(.+)$/i.exec(trimmed))) return "额度重置倒计时：" + m[1];
    if ((m = /^Refreshes?\s+in\s+(.+)$/i.exec(trimmed))) return "额度刷新倒计时：" + m[1];
    if ((m = /^(\d+%)\s+remaining$/i.exec(trimmed))) return "剩余 " + m[1];
    if ((m = /^(\d+%)\s+used$/i.exec(trimmed))) return "已用 " + m[1];
    return null;
  }

  function isMaterialIcon(el) {
    if (!el || !el.className || typeof el.className !== "string") return false;
    var cls = el.className;
    return cls.indexOf("material-icons") !== -1 || cls.indexOf("material-symbols") !== -1 || cls.indexOf("google-symbols") !== -1;
  }

  function isSkipped(node) {
    var el = node && node.nodeType === 3 ? node.parentElement : node;
    while (el) {
      if (el.tagName && SKIP_TAGS[el.tagName]) return true;
      if (el.isContentEditable) return true;
      if (isMaterialIcon(el)) return true;
      el = el.parentElement;
    }
    return false;
  }

  var stats = { hits: 0, totalHits: 0, shadows: 0 };

  function translateTextNode(node) {
    if (!node || !node.nodeValue) return;
    var raw = node.nodeValue;
    var trimmed = raw.trim();
    var mapped = lookup(trimmed);
    if (mapped && mapped !== trimmed) {
      node.nodeValue = raw.replace(trimmed, mapped);
      stats.hits++;
      stats.totalHits++;
    }
  }

  function translateAttrs(el) {
    if (!el || el.nodeType !== 1 || (el.tagName && SKIP_TAGS[el.tagName])) return;
    var attrs = ["placeholder", "aria-label", "title"];
    for (var i = 0; i < attrs.length; i++) {
      var val = el.getAttribute(attrs[i]);
      var mapped = lookup(val);
      if (mapped && mapped !== val) {
        el.setAttribute(attrs[i], mapped);
        stats.hits++;
        stats.totalHits++;
      }
    }
  }

  var observedRoots = new WeakSet();

  function observeRoot(root) {
    if (!root || observedRoots.has(root)) return;
    observedRoots.add(root);
    try {
      var mo = new MutationObserver(function (mutations) {
        if (!window.__agZhEnabled) return;
        for (var i = 0; i < mutations.length; i++) {
          var m = mutations[i];
          if (m.type === "characterData") {
            if (!isSkipped(m.target)) translateTextNode(m.target);
          } else if (m.type === "childList") {
            for (var j = 0; j < m.addedNodes.length; j++) {
              walk(m.addedNodes[j]);
            }
          }
        }
      });
      mo.observe(root, { childList: true, subtree: true, characterData: true });
    } catch (e) {}
  }

  function walk(node) {
    if (!node) return;
    var nt = node.nodeType;
    if (nt === 3) {
      if (!isSkipped(node)) translateTextNode(node);
      return;
    }
    if (nt !== 1 && nt !== 11 && nt !== 9) return;
    if (nt === 1) {
      if (isSkipped(node)) return;
      translateAttrs(node);
      if (node.shadowRoot) {
        stats.shadows++;
        observeRoot(node.shadowRoot);
        walk(node.shadowRoot);
      }
    }
    var children = node.childNodes;
    if (children) {
      for (var i = 0; i < children.length; i++) {
        walk(children[i]);
      }
    }
  }

  function injectMobileCodeCss() {
    try {
      if (!document.head || document.getElementById("__ag_mobile_css")) return;
      var st = document.createElement("style");
      st.id = "__ag_mobile_css";
      st.textContent = "pre, code { -webkit-overflow-scrolling: touch; } pre { overflow-x: auto !important; max-width: 100% !important; font-size: 12px !important; line-height: 1.45 !important; }";
      document.head.appendChild(st);
    } catch (e) {}
  }

  function applyTheme(mode) {
    try {
      if (!document.documentElement) return;
      if (mode === "light") {
        document.documentElement.style.colorScheme = "light";
        document.documentElement.classList.remove("dark");
        document.documentElement.classList.add("light");
        if (document.documentElement.getAttribute("data-theme") === "dark") {
          document.documentElement.setAttribute("data-theme", "light");
        }
      } else if (mode === "dark") {
        document.documentElement.style.colorScheme = "dark";
        document.documentElement.classList.remove("light");
        document.documentElement.classList.add("dark");
        if (document.documentElement.getAttribute("data-theme") === "light") {
          document.documentElement.setAttribute("data-theme", "dark");
        }
      } else {
        document.documentElement.style.colorScheme = "light dark";
      }
    } catch (e) {}
  }

  function injectPromptText(text) {
    try {
      var target = document.querySelector("textarea, [contenteditable='true']");
      if (!target) return false;
      target.focus();
      if (target.tagName === "TEXTAREA" || target.tagName === "INPUT") {
        var nativeSetter = Object.getOwnPropertyDescriptor(window.HTMLTextAreaElement.prototype, "value");
        if (nativeSetter && nativeSetter.set) {
          nativeSetter.set.call(target, text);
        } else {
          target.value = text;
        }
        target.dispatchEvent(new Event("input", { bubbles: true }));
        target.dispatchEvent(new Event("change", { bubbles: true }));
      } else {
        target.textContent = text;
        target.dispatchEvent(new InputEvent("input", { bubbles: true, data: text, inputType: "insertText" }));
      }
      return true;
    } catch (e) {
      return false;
    }
  }

  function clickByTextOrAria(patterns) {
    var nodes = document.querySelectorAll("button, a, [role='button'], [role='menuitem'], li, div");
    for (var i = 0; i < nodes.length; i++) {
      var el = nodes[i];
      var aria = (el.getAttribute("aria-label") || el.getAttribute("title") || "").trim();
      var txt = (el.childNodes.length <= 3 ? (el.innerText || "").trim() : "");
      for (var p = 0; p < patterns.length; p++) {
        var pat = patterns[p];
        if (aria === pat || txt === pat || aria.toLowerCase() === pat.toLowerCase() || txt.toLowerCase() === pat.toLowerCase()) {
          el.click();
          return true;
        }
      }
    }
    return false;
  }

  function openQuotaPanel() {
    if (clickByTextOrAria(["模型与额度", "Models", "用量与额度", "Usage", "额度", "Quota"])) {
      return;
    }
    var openedSettings = clickByTextOrAria(["设置", "Settings"]);
    if (openedSettings) {
      setTimeout(function () {
        clickByTextOrAria(["模型与额度", "Models", "用量与额度", "Usage", "额度", "Quota"]);
      }, 380);
    }
  }

  function postToTop(payload) {
    try {
      if (window.top && window.top !== window) {
        window.top.postMessage(payload, "*");
      } else if (window.AndroidBridge) {
        if (payload.type === "AG_NOTIFY") {
          window.AndroidBridge.notify(payload.title || "反重力远程", payload.body || "");
        } else if (payload.type === "AG_TOAST") {
          window.AndroidBridge.toast(payload.text || "");
        } else if (payload.type === "AG_DISCONNECTED") {
          window.AndroidBridge.onInstanceDisconnected();
        } else if (payload.type === "AG_CONNECTED") {
          window.AndroidBridge.onInstanceConnected();
        } else if (payload.type === "AG_ACCOUNT_DETECTED") {
          window.AndroidBridge.onAccountDetected(payload.email || "", payload.name || "");
        }
      }
    } catch (e) {}
  }

  function broadcastToIframes(payload) {
    try {
      var frames = document.querySelectorAll("iframe");
      for (var i = 0; i < frames.length; i++) {
        try {
          if (frames[i].contentWindow) {
            frames[i].contentWindow.postMessage(payload, "*");
          }
        } catch (e) {}
      }
    } catch (e) {}
  }

  function sweepAll() {
    injectMobileCodeCss();
    if (!window.__agZhEnabled) return "disabled";
    stats.hits = 0;
    stats.shadows = 0;
    if (document.documentElement) {
      observeRoot(document.documentElement);
      walk(document.documentElement);
    }
    if (window.__agClosedShadows && window.__agClosedShadows.length) {
      for (var i = 0; i < window.__agClosedShadows.length; i++) {
        var sr = window.__agClosedShadows[i];
        if (sr) {
          stats.shadows++;
          observeRoot(sr);
          walk(sr);
        }
      }
    }
    return "total=" + stats.totalHits + ",now=" + stats.hits + ",shadows=" + stats.shadows;
  }

  window.__agZhEnabled = true;
  window.__agApplyZh = sweepAll;
  window.__agBroadcast = broadcastToIframes;

  window.addEventListener("message", function (ev) {
    try {
      var d = ev && ev.data;
      if (!d || !d.type) return;
      if (d.type === "AG_ZH_SET") {
        window.__agZhEnabled = !!d.enabled;
        if (window.__agZhEnabled) sweepAll();
      } else if (d.type === "AG_THEME_SET") {
        applyTheme(d.mode);
      } else if (d.type === "AG_INJECT_PROMPT") {
        if (injectPromptText(d.text)) {
          postToTop({ type: "AG_TOAST", text: "已填入快捷指令，点发送即可" });
        }
      } else if (d.type === "AG_OPEN_QUOTA") {
        openQuotaPanel();
      } else if (d.type === "AG_NEED_RELOAD" && window === window.top) {
        location.reload();
      } else if (d.type === "AG_NOTIFY" && window === window.top && window.AndroidBridge) {
        window.AndroidBridge.notify(d.title || "反重力远程", d.body || "");
      } else if (d.type === "AG_TOAST" && window === window.top && window.AndroidBridge) {
        window.AndroidBridge.toast(d.text || "");
      } else if (d.type === "AG_INSTALL_APK" && window === window.top && window.AndroidBridge) {
        window.AndroidBridge.installApk(d.url || "");
      } else if (d.type === "AG_DISCONNECTED" && window === window.top && window.AndroidBridge) {
        window.AndroidBridge.onInstanceDisconnected();
      } else if (d.type === "AG_CONNECTED" && window === window.top && window.AndroidBridge) {
        window.AndroidBridge.onInstanceConnected();
      } else if (d.type === "AG_ACCOUNT_DETECTED" && window === window.top && window.AndroidBridge) {
        window.AndroidBridge.onAccountDetected(d.email || "", d.name || "");
      }
    } catch (e) {}
  });

  var disconnectSince = 0;
  var disconnectReported = false;
  var workingSince = 0;
  var approvalNotified = false;
  var lastDetectedEmail = "";

  function detectActiveAccount() {
    try {
      var emailRe = /[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}/;
      var email = "";
      var name = "";

      if (location.hostname.indexOf("accounts.google.com") !== -1) {
        var inp = document.querySelector("input[type='email'], input[name='identifier']");
        if (inp && inp.value && emailRe.test(inp.value.trim())) {
          email = inp.value.trim().toLowerCase();
        }
      } else {
        var candidates = document.querySelectorAll("[aria-label*='@'], [title*='@'], a[href*='SignOutOptions'], button[aria-label*='Google']");
        for (var i = 0; i < candidates.length; i++) {
          var lbl = (candidates[i].getAttribute("aria-label") || candidates[i].getAttribute("title") || "").trim();
          var m = emailRe.exec(lbl);
          if (m) {
            email = m[0].toLowerCase();
            var nm = lbl.replace(/Google\s*(Account|账号)[:：]?\s*/i, "").replace(m[0], "").replace(/[()（）\n\r]/g, " ").trim();
            if (nm && nm.length <= 24) name = nm;
            break;
          }
        }
        if (!email && document.body) {
          var qm = /[?&]authuser=([^&]+)/i.exec(location.search || "");
          if (qm) {
            var dec = decodeURIComponent(qm[1]);
            if (emailRe.test(dec)) email = dec.toLowerCase();
          }
        }
      }

      if (email && email !== lastDetectedEmail) {
        lastDetectedEmail = email;
        postToTop({ type: "AG_ACCOUNT_DETECTED", email: email, name: name });
      }
    } catch (e) {}
  }

  function checkHealthAndAlerts() {
    detectActiveAccount();
    try {
      if (!document.body) return;
      var txt = document.body.innerText || "";
      var isStuck = txt.indexOf("实例连接已断开") !== -1
        || txt.indexOf("Instance disconnected") !== -1
        || txt.indexOf("正在连接到电脑实例") !== -1
        || txt.indexOf("Connecting to instance") !== -1;
      var hasSelectorBtn = txt.indexOf("返回实例选择页") !== -1 || txt.indexOf("Go to Instance Selector") !== -1;
      if (hasSelectorBtn) {
        if (!disconnectSince) disconnectSince = Date.now();
        if (Date.now() - disconnectSince >= 3500) {
          disconnectSince = 0;
          if (!clickByTextOrAria(["返回实例选择页", "Go to Instance Selector"])) {
            postToTop({ type: "AG_DISCONNECTED" });
          }
        }
      } else if (isStuck) {
        if (!disconnectSince) disconnectSince = Date.now();
        var elapsed = Date.now() - disconnectSince;
        if (elapsed >= 7000 && !disconnectReported) {
          disconnectReported = true;
          postToTop({ type: "AG_DISCONNECTED" });
        }
        if (elapsed > 10000 && elapsed < 12500) {
          try { window.dispatchEvent(new Event("online")); } catch (e) {}
        } else if (elapsed >= 20000) {
          disconnectSince = 0;
          disconnectReported = false;
          postToTop({ type: "AG_NEED_RELOAD" });
          if (window === window.top) location.reload();
        }
      } else {
        if (disconnectSince > 0 || disconnectReported) {
          postToTop({ type: "AG_CONNECTED" });
        }
        disconnectSince = 0;
        disconnectReported = false;
      }

      var hasStopBtn = !!document.querySelector("button[aria-label='Stop'], button[aria-label='停止']");
      var isWorking = hasStopBtn || txt.indexOf("Thinking...") !== -1 || txt.indexOf("思考中...") !== -1;
      if (isWorking) {
        if (!workingSince) workingSince = Date.now();
      } else if (workingSince > 0) {
        var dur = Date.now() - workingSince;
        workingSince = 0;
        if (dur >= 4000) {
          postToTop({
            type: "AG_NOTIFY",
            title: "反重力任务已完成",
            body: "智能体已完成本轮回复，点击查看结果"
          });
        }
      }

      var hasApproval = false;
      var btns = document.querySelectorAll("button");
      for (var i = 0; i < btns.length; i++) {
        var bt = (btns[i].innerText || "").trim();
        if (bt === "Approve" || bt === "Allow Once" || bt === "Allow Always" || bt === "Proceed"
            || bt === "批准" || bt === "允许一次" || bt === "继续执行") {
          hasApproval = true;
          break;
        }
      }
      if (hasApproval && !approvalNotified) {
        approvalNotified = true;
        postToTop({
          type: "AG_NOTIFY",
          title: "等待你的授权确认",
          body: "智能体正在请求批准执行操作，请回到应用确认"
        });
      } else if (!hasApproval) {
        approvalNotified = false;
      }
    } catch (e) {}
  }

  setInterval(sweepAll, 600);
  setInterval(checkHealthAndAlerts, 2500);
  document.addEventListener("click", function (ev) {
    try {
      var el = ev.target;
      while (el && el.tagName !== "A") el = el.parentElement;
      if (el && el.href) {
        var cleanHref = el.href.split("?")[0].split("#")[0].toLowerCase();
        if (cleanHref.endsWith(".apk")) {
          ev.preventDefault();
          ev.stopPropagation();
          if (window.top && window.top !== window) {
            window.top.postMessage({ type: "AG_INSTALL_APK", url: el.href }, "*");
          } else if (window.AndroidBridge) {
            window.AndroidBridge.installApk(el.href);
          }
          return;
        }
      }
    } catch (e) {}
    setTimeout(sweepAll, 100);
    setTimeout(sweepAll, 350);
  }, true);
  document.addEventListener("touchend", function () {
    setTimeout(sweepAll, 120);
    setTimeout(sweepAll, 400);
  }, true);

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", sweepAll);
  } else {
    sweepAll();
  }
})();

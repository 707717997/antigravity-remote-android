(function () {
  if (window.__agZhPatchedV2) return;
  window.__agZhPatchedV2 = true;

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
    "Models": "模型",
    "Model": "模型",
    "Model Selection": "模型选择",
    "Browser": "浏览器",
    "Give Feedback": "意见反馈",
    "Feedback": "意见反馈",
    "Send Feedback": "发送反馈",
    "Account": "账号",
    "Accounts": "账号",
    "Billing": "账单",
    "Usage": "用量",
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
    "Plan": "计划",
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
    "Browser Allowlist": "浏览器允许域名列表",
    "Browser automation": "浏览器自动化",
    "Report a bug": "反馈问题",
    "Feature request": "功能建议",
    "System default": "跟随系统默认"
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

  function sweepAll() {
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

  window.addEventListener("message", function (ev) {
    try {
      if (ev && ev.data && ev.data.type === "AG_ZH_SET") {
        window.__agZhEnabled = !!ev.data.enabled;
        if (window.__agZhEnabled) sweepAll();
      }
    } catch (e) {}
  });

  function broadcastToIframes(enabled) {
    try {
      var frames = document.querySelectorAll("iframe");
      for (var i = 0; i < frames.length; i++) {
        try {
          if (frames[i].contentWindow) {
            frames[i].contentWindow.postMessage({ type: "AG_ZH_SET", enabled: enabled }, "*");
          }
        } catch (e) {}
      }
    } catch (e) {}
  }

  window.__agBroadcastZh = broadcastToIframes;

  var disconnectSince = 0;
  function checkConnectionHealth() {
    try {
      if (!document.body) return;
      var txt = document.body.innerText || "";
      var isStuck = txt.indexOf("实例连接已断开") !== -1
        || txt.indexOf("Instance disconnected") !== -1
        || txt.indexOf("正在连接到电脑实例") !== -1
        || txt.indexOf("Connecting to instance") !== -1;
      if (isStuck) {
        if (!disconnectSince) disconnectSince = Date.now();
        var elapsed = Date.now() - disconnectSince;
        if (elapsed > 10000 && elapsed < 12000) {
          try { window.dispatchEvent(new Event("online")); } catch (e) {}
        } else if (elapsed >= 18000) {
          disconnectSince = 0;
          try {
            if (window.top && window.top !== window) {
              window.top.postMessage({ type: "AG_NEED_RELOAD" }, "*");
            } else {
              location.reload();
            }
          } catch (e) {
            location.reload();
          }
        }
      } else {
        disconnectSince = 0;
      }
    } catch (e) {}
  }

  window.addEventListener("message", function (ev) {
    try {
      if (ev && ev.data && ev.data.type === "AG_NEED_RELOAD" && window === window.top) {
        location.reload();
      }
    } catch (e) {}
  });

  setInterval(sweepAll, 600);
  setInterval(checkConnectionHealth, 2500);
  document.addEventListener("click", function () {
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

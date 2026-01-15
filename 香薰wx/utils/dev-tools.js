const { exec } = require('child_process');
const path = require('path');

// 获取项目路径
const projectPath = path.resolve(__dirname, '../');

// 尝试使用微信开发者工具的命令行工具打开项目
// 这里尝试两种常见的安装路径
const cliPath1 = '"C:\\Program Files\\Tencent\\微信开发者工具\\cli.bat"';
const cliPath2 = '"C:\\Program Files (x86)\\Tencent\\微信开发者工具\\cli.bat"';

// 构造命令
const openProjectCommand = 'open --project';

console.log('正在启动微信开发者工具...');
console.log('项目路径:', projectPath);

// 尝试执行命令，先尝试第一个路径，如果失败再尝试第二个路径
function tryStartWechatDevTools(cliPath) {
  const command = `${cliPath} ${openProjectCommand} "${projectPath}"`;
  
  exec(command, (error, stdout, stderr) => {
    if (error) {
      console.error(`使用路径 ${cliPath} 启动微信开发者工具时出错:`, error);
      return false;
    }
    
    if (stderr) {
      console.error('stderr:', stderr);
    }
    
    if (stdout) {
      console.log('stdout:', stdout);
    }
    
    console.log('微信开发者工具启动命令已执行');
    return true;
  });
}

// 先尝试第一个路径
if (!tryStartWechatDevTools(cliPath1)) {
  // 如果失败，尝试第二个路径
  tryStartWechatDevTools(cliPath2);
}
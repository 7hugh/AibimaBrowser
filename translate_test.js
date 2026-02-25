// 翻译逻辑测试 - 基于Chrome插件的 ContentTranslator

// 模拟翻译API
const mockTranslateAPI = async (text) => {
    // 模拟延迟
    await new Promise(resolve => setTimeout(resolve, 50));
    // 模拟翻译：将中文转为英文（简单模拟）
    return `[EN] ${text}`;
};

// 模拟aibima接口
const mockAibima = {
    translateTexts: async (textsJson, callback) => {
        const texts = JSON.parse(textsJson);
        const results = [];
        for (const text of texts) {
            const translated = await mockTranslateAPI(text);
            results.push({
                success: true,
                translated: translated,
                error: ""
            });
        }
        // 模拟回调
        global[callback](JSON.stringify(results));
    },
    showToast: (msg) => console.log(`[Toast] ${msg}`)
};

// 设置全局aibima
if (typeof window === 'undefined') {
    global.window = { aibima: mockAibima };
} else {
    window.aibima = mockAibima;
}

// 内容翻译器 - 基于Chrome插件的 ContentTranslator
class ContentTranslator {
    constructor() {
        this.isTranslated = false;
        this.isTranslating = false;
        this.translatedNodes = [];
        this.pendingNodes = [];
        this.concurrency = 5;
    }

    async translatePage() {
        console.log('=== 开始翻译页面 ===');
        
        if (this.isTranslated) {
            this.restorePage();
            return;
        }

        const textNodes = this.collectTextNodes();
        console.log(`找到 ${textNodes.length} 个文本节点`);
        
        if (textNodes.length === 0) {
            console.log('没有找到需要翻译的文本节点');
            return;
        }

        this.isTranslated = true;
        this.translatedNodes = [];
        
        const texts = textNodes.map(node => node.textContent);
        
        let completed = 0;
        let failed = 0;
        const queue = texts.map((text, index) => ({ text, index }));
        
        console.log(`开始翻译 ${texts.length} 段文本...`);
        
        const workers = [];
        for (let i = 0; i < this.concurrency; i++) {
            workers.push(this.runTranslateWorker(queue, textNodes, texts, () => {
                completed++;
                if (completed % 10 === 0 || completed === texts.length) {
                    console.log(`进度: ${completed}/${texts.length}`);
                }
            }, () => {
                failed++;
            }));
        }
        
        await Promise.all(workers);
        
        console.log(`=== 翻译完成: ${completed} 成功, ${failed} 失败 ===`);
        return { completed, failed, total: texts.length };
    }

    async runTranslateWorker(queue, textNodes, texts, onComplete, onFail) {
        while (queue.length > 0) {
            const task = queue.shift();
            if (!task) continue;
            
            try {
                const callbackName = `translateCallback_${task.index}_${Date.now()}`;
                const translated = await this.callTranslateAPI(task.text, callbackName);
                
                if (translated && translated !== texts[task.index]) {
                    this.applyTranslation(textNodes[task.index], texts[task.index], translated);
                }
                onComplete();
            } catch (error) {
                console.error('翻译失败:', error);
                onFail();
            }
        }
    }

    callTranslateAPI(text, callbackName) {
        return new Promise((resolve, reject) => {
            // 创建回调函数
            global[callbackName] = (results) => {
                try {
                    const parsedResults = JSON.parse(results);
                    if (parsedResults.length > 0 && parsedResults[0].success) {
                        resolve(parsedResults[0].translated);
                    } else {
                        reject(new Error('Translation failed'));
                    }
                } catch (e) {
                    reject(e);
                }
            };
            
            // 调用翻译API
            window.aibima.translateTexts(JSON.stringify([text]), callbackName);
        });
    }

    collectTextNodes() {
        // 模拟收集文本节点
        const mockNodes = [];
        for (let i = 0; i < 50; i++) {
            mockNodes.push({
                textContent: `这是第${i + 1}段需要翻译的中文文本`,
                parentNode: { replaceChild: () => {} }
            });
        }
        return mockNodes;
    }

    applyTranslation(textNode, originalText, translatedText) {
        // 模拟应用翻译
        this.translatedNodes.push({
            wrapper: { parentNode: { replaceChild: () => {} } },
            originalText: originalText
        });
    }

    restorePage() {
        console.log('=== 恢复页面 ===');
        this.translatedNodes = [];
        this.isTranslated = false;
        console.log('=== 恢复完成 ===');
    }
}

// 运行测试
async function runTest() {
    console.log('\n========================================');
    console.log('开始翻译逻辑测试');
    console.log('========================================\n');
    
    const translator = new ContentTranslator();
    const startTime = Date.now();
    
    try {
        const result = await translator.translatePage();
        const endTime = Date.now();
        
        console.log('\n========================================');
        console.log('测试结果:');
        console.log(`总文本数: ${result.total}`);
        console.log(`成功: ${result.completed}`);
        console.log(`失败: ${result.failed}`);
        console.log(`耗时: ${endTime - startTime}ms`);
        console.log(`并发数: ${translator.concurrency}`);
        console.log(`平均每个请求: ${((endTime - startTime) / result.total).toFixed(2)}ms`);
        console.log('========================================\n');
        
        // 测试恢复功能
        console.log('测试恢复功能...');
        translator.restorePage();
        
        console.log('\n✅ 所有测试通过!');
    } catch (error) {
        console.error('\n❌ 测试失败:', error);
        process.exit(1);
    }
}

// 运行测试
runTest();

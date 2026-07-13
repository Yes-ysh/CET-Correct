<template>
  <div>
    <!-- Tab切换导航 -->
    <div class="bg-white rounded-card shadow-soft p-2 mb-6 inline-flex">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        @click="activeTab = tab.key"
        :class="[
          'px-6 py-2 rounded-xl text-sm font-medium transition-colors',
          activeTab === tab.key ? 'tab-active' : 'text-gray-500 hover:text-gray-700'
        ]"
      >
        <i :class="[tab.icon, 'mr-2']"></i>{{ tab.label }}
      </button>
    </div>

    <!-- 子面板1：线上题库 -->
    <div v-show="activeTab === 'question'" class="lib-tab-panel">
      <!-- 模式1：试卷列表（默认）-->
      <div v-if="examMode === 'list'">
        <div class="flex justify-between items-center mb-6">
          <h1 class="text-2xl font-bold text-gray-800">线上题库</h1>
          <button class="bg-blue-600 text-white px-5 py-3 rounded-xl hover:bg-blue-700 transition-colors">
            <i class="fas fa-plus mr-2"></i>创建试卷
          </button>
        </div>

        <div class="flex gap-7">
          <!-- 左侧分类 -->
          <section class="w-[220px] bg-white rounded-3xl p-5 h-fit shadow-sm">
            <div
              class="bg-blue-50 rounded-xl px-4 py-4 flex justify-between text-blue-600 font-semibold cursor-pointer"
              @click="activeCategory = 'all'"
              :class="{ 'ring-2 ring-blue-200': activeCategory === 'all' }"
            >
              全部试卷
              <span>128</span>
            </div>
            <div
              v-for="c in paperCategories"
              :key="c.key"
              class="flex justify-between items-center py-4 px-3 cursor-pointer rounded-xl hover:bg-blue-50/70 transition-colors"
              :class="{ 'bg-blue-50 text-blue-600 font-medium': activeCategory === c.key }"
              @click="activeCategory = c.key"
            >
              <span>{{ c.label }}</span>
              <span :class="activeCategory === c.key ? 'text-blue-600' : 'text-gray-400'">{{ c.count }}</span>
            </div>
          </section>

          <!-- 右侧 -->
          <section class="flex-1">
            <!-- 筛选栏 -->
            <div class="bg-white rounded-3xl p-5 mb-6 flex items-center gap-5 shadow-sm flex-wrap">
              <select v-model="filterExamType" class="h-[42px] px-5 rounded-xl border border-gray-200 bg-white text-sm focus:outline-none focus:border-blue-500">
                <option value="">考试类型</option>
                <option value="四六级">四六级</option>
                <option value="考研">考研</option>
              </select>
              <select v-model="filterYear" class="h-[42px] px-5 rounded-xl border border-gray-200 bg-white text-sm focus:outline-none focus:border-blue-500">
                <option value="">年份</option>
                <option value="2024">2024</option>
                <option value="2023">2023</option>
              </select>
              <select v-model="filterQType" class="h-[42px] px-5 rounded-xl border border-gray-200 bg-white text-sm focus:outline-none focus:border-blue-500">
                <option value="">题目类型</option>
                <option value="真题">真题</option>
                <option value="模拟题">模拟题</option>
              </select>
              <select v-model="filterStatus" class="h-[42px] px-5 rounded-xl border border-gray-200 bg-white text-sm focus:outline-none focus:border-blue-500">
                <option value="">状态</option>
                <option value="doing">未完成</option>
                <option value="done">已完成</option>
              </select>

              <div class="ml-auto relative">
                <i class="fas fa-search absolute left-4 top-1/2 -translate-y-1/2 text-gray-400"></i>
                <input
                  v-model="filterKeyword"
                  placeholder="搜索试卷关键词"
                  class="w-[260px] h-10 rounded-xl border border-gray-200 pl-10 pr-4 text-sm focus:outline-none focus:border-blue-500"
                />
              </div>
            </div>

            <!-- 试卷列表 -->
            <div class="space-y-5">
              <div
                v-for="paper in filteredPapers"
                :key="paper.id"
                class="paper-card bg-white rounded-3xl p-6 flex gap-6 shadow-sm"
                :style="{ borderLeftWidth: '4px', borderLeftStyle: 'solid', borderLeftColor: paper.borderColor }"
              >
                <!-- 左侧封面 -->
                <div
                  class="w-32 h-40 rounded-xl text-white flex flex-col items-center justify-center flex-shrink-0"
                  :style="{ background: paper.coverGradient }"
                >
                  <i :class="[paper.coverIcon, 'text-4xl mb-3']"></i>
                  <span>{{ paper.coverLabel1 }}</span>
                  <span>{{ paper.coverLabel2 }}</span>
                </div>

                <!-- 中间内容 -->
                <div class="flex-1 min-w-0">
                  <div class="flex justify-between items-start">
                    <h2 class="text-xl font-semibold text-gray-800">{{ paper.title }}</h2>
                    <span class="text-gray-400 text-sm">{{ paper.updateText }}</span>
                  </div>

                  <div class="mt-3 flex gap-2 flex-wrap">
                    <span
                      v-for="(t, i) in paper.tags"
                      :key="i"
                      class="px-4 py-1.5 rounded-full text-xs"
                      :class="t.style"
                    >{{ t.text }}</span>
                  </div>

                  <div class="grid grid-cols-4 mt-6 text-sm gap-4">
                    <div v-if="paper.stat1">
                      <span class="text-gray-500">{{ paper.stat1.label }}</span>
                      <br />
                      <b class="text-lg mt-1 inline-block">{{ paper.stat1.value }}</b>
                    </div>
                    <div v-if="paper.stat2">
                      <span class="text-gray-500">{{ paper.stat2.label }}</span>
                      <br />
                      <b class="text-lg mt-1 inline-block">{{ paper.stat2.value }}</b>
                    </div>
                    <div v-if="paper.stat3">
                      <span class="text-gray-500">{{ paper.stat3.label }}</span>
                      <br />
                      <b class="text-lg mt-1 inline-block">{{ paper.stat3.value }}</b>
                    </div>
                    <div v-if="paper.stat4">
                      <span class="text-gray-500">{{ paper.stat4.label }}</span>
                      <br />
                      <b class="text-lg mt-1 inline-block">{{ paper.stat4.value }}</b>
                    </div>
                  </div>

                  <div v-if="paper.progress !== undefined" class="mt-5">
                    <div class="flex justify-between text-sm">
                      <span>完成进度</span>
                      <span>{{ paper.progress }}%</span>
                    </div>
                    <div class="h-2 bg-gray-100 rounded-full mt-2">
                      <div
                        class="h-full bg-blue-500 rounded-full transition-all"
                        :style="{ width: paper.progress + '%' }"
                      ></div>
                    </div>
                  </div>
                  <div v-else class="mt-6 text-sm text-gray-600">
                    {{ paper.simpleDesc }}
                  </div>
                </div>

                <!-- 右侧按钮 -->
                <div class="flex flex-col justify-center gap-3 flex-shrink-0">
                  <button
                    v-if="paper.statusBtn"
                    class="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-medium transition-colors whitespace-nowrap"
                    @click="startExam(paper)"
                  >
                    {{ paper.statusBtn }}
                  </button>
                  <button
                    v-if="paper.secondaryBtn"
                    class="border border-gray-200 bg-white px-5 py-2.5 rounded-xl hover:border-blue-500 hover:text-blue-600 transition-colors whitespace-nowrap"
                  >
                    {{ paper.secondaryBtn }}
                  </button>
                </div>
              </div>
            </div>
          </section>
        </div>
      </div>

      <!-- 模式2：答题模式（点击开始考试后）-->
      <div v-else class="bg-white rounded-card shadow-soft overflow-hidden">
        <!-- 顶部答题栏 -->
        <div class="border-b border-gray-100 px-6 py-4 flex items-center justify-between bg-gradient-to-r from-blue-50 to-white">
          <div class="flex items-center gap-4">
            <button
              class="text-gray-400 hover:text-blue-600 transition-colors"
              @click="backToPaperList"
              title="返回试卷列表"
            >
              <i class="fas fa-arrow-left text-lg"></i>
            </button>
            <span class="font-medium text-gray-800">{{ currentPaper.title }}</span>
            <span class="text-xs text-gray-400 bg-white px-3 py-1 rounded-full border border-gray-200">仔细阅读部分</span>
          </div>
          <div class="flex items-center gap-4">
            <div class="flex items-center gap-2 bg-white px-4 py-2 rounded-xl border border-blue-500/20">
              <i class="fas fa-clock text-blue-600"></i>
              <span class="font-mono font-bold text-blue-600">{{ formatTime(timer) }}</span>
            </div>
            <button class="btn-primary px-5 py-2 rounded-xl text-sm font-medium" @click="handleSubmit">
              交卷
            </button>
          </div>
        </div>
        <!-- 主体内容区 -->
        <div class="flex">
          <!-- 左侧题干区 -->
          <div class="flex-1 p-8 border-r border-gray-100">
            <!-- 阅读文章 -->
            <div class="mb-10">
              <div class="text-sm text-gray-500 mb-4 font-medium">Passage One</div>
              <div class="text-sm leading-loose text-gray-700 space-y-4">
                <p>The ongoing digital transformation has fundamentally reshaped how higher education institutions deliver learning experiences. Over the past decade, online course enrollment has grown by more than 200%, with millions of students now accessing lectures, assignments, and assessments entirely through web-based platforms.</p>
                <p>Proponents argue that digital learning tools offer unprecedented flexibility, allowing students to progress at their own pace and review materials repeatedly. Advanced learning management systems can track individual performance, identify knowledge gaps, and deliver personalized content tailored to each student's strengths and weaknesses.</p>
                <p>However, critics point to significant drawbacks. Studies consistently show that students in fully online courses score 5-10% lower on standardized assessments compared to peers in traditional classroom settings. The absence of in-person interaction reduces accountability, and many learners struggle with self-discipline without structured schedules and face-to-face instructor guidance.</p>
                <p>Recent research suggests that the most effective model may be a hybrid approach, combining digital resources with regular in-person instruction. This blended format retains the flexibility of online learning while providing the social accountability and immediate feedback that classroom environments offer.</p>
              </div>
            </div>
            <!-- 题目 -->
            <div class="space-y-6">
              <div v-for="(q, qIdx) in currentQuestions" :key="q.id" v-show="currentQuestionIndex === qIdx">
                <div class="font-medium mb-4 text-gray-800">{{ q.num }}. {{ q.stem }}</div>
                <div class="space-y-3">
                  <label
                    v-for="(opt, oIdx) in q.options"
                    :key="oIdx"
                    @click="selectOption(q.id, oIdx)"
                    :class="[
                      'flex items-start gap-4 p-4 rounded-xl border cursor-pointer transition-colors',
                      answers[q.id] === oIdx
                        ? 'border-blue-600 bg-blue-50/60'
                        : 'border-gray-200 hover:bg-blue-50/50'
                    ]"
                  >
                    <input
                      type="radio"
                      :name="'q' + q.id"
                      :checked="answers[q.id] === oIdx"
                      class="mt-0.5 accent-blue-600"
                      @click.stop="selectOption(q.id, oIdx)"
                    >
                    <span class="text-sm text-gray-700">{{ ['A', 'B', 'C', 'D'][oIdx] }}) {{ opt }}</span>
                  </label>
                </div>
              </div>
            </div>
            <!-- 底部导航 -->
            <div class="flex justify-between mt-12 pt-6 border-t border-gray-100">
              <button
                @click="prevQuestion"
                :disabled="currentQuestionIndex === 0"
                :class="[
                  'px-6 py-2.5 border rounded-xl text-sm transition-colors bg-white',
                  currentQuestionIndex === 0
                    ? 'border-gray-200 text-gray-300 cursor-not-allowed'
                    : 'border-gray-200 text-gray-600 hover:border-blue-600 hover:text-blue-600'
                ]"
              >
                <i class="fas fa-angle-left mr-1"></i>上一题
              </button>
              <div class="text-sm text-gray-500">第 {{ currentQuestionIndex + 46 }} 题 / 共 {{ totalQuestions }} 题</div>
              <button
                @click="nextQuestion"
                :disabled="currentQuestionIndex === currentQuestions.length - 1"
                :class="[
                  'px-6 py-2.5 rounded-xl text-sm font-medium transition-colors',
                  currentQuestionIndex === currentQuestions.length - 1
                    ? 'bg-gray-200 text-gray-400 cursor-not-allowed'
                    : 'btn-primary'
                ]"
              >
                下一题<i class="fas fa-angle-right ml-1"></i>
              </button>
            </div>
          </div>
          <!-- 右侧答题卡 -->
          <div class="w-80 p-6 bg-gray-50/50">
            <div class="font-medium mb-6 text-gray-800">答题卡</div>

            <div class="mb-6">
              <div class="text-xs text-gray-500 mb-3">仔细阅读 (46-55)</div>
              <div class="grid grid-cols-5 gap-3">
                <button
                  v-for="n in 10"
                  :key="'read' + n"
                  @click="jumpToQuestion(n - 1)"
                  :class="[
                    'w-10 h-10 rounded-xl text-xs font-medium transition-colors',
                    getAnswerCardClass(n - 1)
                  ]"
                >{{ n + 45 }}</button>
              </div>
            </div>
            <div class="mb-6">
              <div class="text-xs text-gray-500 mb-3">信息匹配 (56-65)</div>
              <div class="grid grid-cols-5 gap-3">
                <button
                  v-for="n in 10"
                  :key="'match' + n"
                  class="w-10 h-10 rounded-xl bg-white border border-gray-200 text-xs text-gray-600 hover:border-blue-500"
                >{{ n + 55 }}</button>
              </div>
            </div>
            <div class="mb-6">
              <div class="text-xs text-gray-500 mb-3">翻译 / 作文</div>
              <div class="grid grid-cols-5 gap-3">
                <button class="w-10 h-10 rounded-xl bg-orange-100 text-orange-500 border border-orange-300 text-xs font-medium">译</button>
                <button class="w-10 h-10 rounded-xl bg-gray-100 text-gray-400 text-xs">作</button>
              </div>
            </div>
            <!-- 答题统计 -->
            <div class="mt-6 pt-6 border-t border-gray-200">
              <div class="flex justify-between text-xs mb-3">
                <span class="text-gray-500">已答</span>
                <span class="text-blue-600 font-bold">{{ answeredCount }} / {{ totalQuestions }}</span>
              </div>
              <div class="w-full bg-gray-200 rounded-full h-2">
                <div class="bg-blue-600 h-2 rounded-full transition-all" :style="{ width: (answeredCount / totalQuestions * 100) + '%' }"></div>
              </div>
            </div>
            <!-- 图例 -->
            <div class="mt-6 space-y-3 text-xs text-gray-500">
              <div class="flex items-center gap-3">
                <span class="w-4 h-4 rounded-lg bg-blue-600"></span>
                <span>已作答</span>
              </div>
              <div class="flex items-center gap-3">
                <span class="w-4 h-4 rounded-lg bg-white border border-gray-300"></span>
                <span>未作答</span>
              </div>
              <div class="flex items-center gap-3">
                <span class="w-4 h-4 rounded-lg bg-orange-100 border border-orange-300"></span>
                <span>主观题</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 子面板2：试题入库 -->
    <div v-show="activeTab === 'upload'" class="lib-tab-panel">
      <div class="mb-8">
        <h2 class="text-xl font-bold text-gray-800 mb-2">试题与试卷入库</h2>
        <p class="text-sm text-gray-500">支持多种上传渠道，自动识别提取试题信息，经审核后归入公共题库</p>
      </div>

      <!-- 四大上传渠道 -->
      <div class="grid grid-cols-4 gap-6 mb-8">
        <div
          v-for="channel in uploadChannels"
          :key="channel.key"
          class="bg-white rounded-card shadow-soft p-6 text-center card-hover cursor-pointer border border-transparent hover:border-primary"
          @click="handleUpload(channel.key)"
        >
          <div class="w-14 h-14 bg-primary-light rounded-xl flex items-center justify-center mx-auto mb-4">
            <i :class="[channel.icon, 'text-2xl text-primary']"></i>
          </div>
          <div class="font-medium mb-1">{{ channel.title }}</div>
          <div class="text-xs text-gray-400">{{ channel.desc }}</div>
        </div>
      </div>

      <!-- 识别+入库结果预览 -->
      <div v-if="lastSavedQuestions.length > 0 || libraryUploading" class="bg-white rounded-card shadow-soft overflow-hidden mb-8">
        <div class="px-6 py-5 border-b border-gray-100 flex items-center justify-between">
          <div>
            <div class="font-medium text-gray-800 text-lg">
              <i class="fas fa-check-circle text-green-500 mr-2"></i>识别入库结果
            </div>
            <div v-if="lastUploadMessage" class="text-xs text-gray-500 mt-1">{{ lastUploadMessage }}</div>
          </div>
          <div class="flex items-center gap-3">
            <div v-if="libraryUploading" class="text-sm text-primary">
              <i class="fas fa-circle-notch fa-spin mr-2"></i>图片识别入库中...（{{ uploadProgress }} / {{ uploadTotal }}）
            </div>
            <button
              class="border border-gray-200 bg-white px-4 py-2 rounded-xl text-xs hover:border-blue-500 hover:text-blue-600"
              @click="lastSavedQuestions = []"
              v-if="lastSavedQuestions.length > 0"
            >
              <i class="fas fa-eye-slash mr-1"></i>隐藏预览
            </button>
            <button
              class="btn-primary px-4 py-2 rounded-xl text-xs"
              @click="confirmSaveBatch"
              :disabled="libraryUploading"
              v-if="lastSavedQuestions.length > 0"
            >
              <i class="fas fa-save mr-1"></i>重新保存编辑项
            </button>
          </div>
        </div>
        <div class="p-6 space-y-4">
          <div
            v-for="(q, qi) in lastSavedQuestions"
            :key="q.id || 'tmp-' + qi"
            class="border border-gray-100 rounded-2xl p-5 hover:border-blue-200 transition-colors bg-gray-50/30"
          >
            <div class="flex justify-between items-start mb-3">
              <div class="flex items-center gap-3 flex-wrap">
                <span class="inline-flex items-center justify-center w-8 h-8 rounded-full bg-primary text-white text-xs font-bold">{{ qi + 1 }}</span>
                <select
                  v-model="q.category"
                  class="border border-gray-200 rounded-xl px-3 py-1.5 text-xs bg-white focus:outline-none focus:border-primary"
                >
                  <option value="仔细阅读">仔细阅读</option>
                  <option value="信息匹配">信息匹配</option>
                  <option value="选词填空">选词填空</option>
                  <option value="听力">听力</option>
                  <option value="翻译">翻译</option>
                  <option value="作文">作文</option>
                </select>
                <span v-if="q.score" class="px-3 py-1 bg-purple-50 text-purple-600 rounded-xl text-xs">{{ q.score }} 分</span>
                <span v-if="q.id" class="px-3 py-1 bg-green-50 text-green-600 rounded-xl text-xs">
                  <i class="fas fa-save mr-1"></i>已入库 id={{ q.id }}
                </span>
                <span v-else class="px-3 py-1 bg-orange-50 text-orange-600 rounded-xl text-xs">待入库</span>
              </div>
              <div class="flex gap-2">
                <select
                  v-model="q.difficulty"
                  class="border border-gray-200 rounded-xl px-3 py-1.5 text-xs bg-white focus:outline-none focus:border-primary"
                >
                  <option :value="1">简单</option>
                  <option :value="2">中等</option>
                  <option :value="3">困难</option>
                </select>
                <button
                  class="border border-red-200 text-red-500 px-3 py-1.5 rounded-xl text-xs hover:bg-red-50"
                  @click="removeFromSavedList(qi)"
                >
                  <i class="fas fa-trash mr-1"></i>移除
                </button>
              </div>
            </div>
            <div class="space-y-3 text-sm">
              <div>
                <label class="text-xs text-gray-500 block mb-1.5">题面（首行作标题，其余为内容）</label>
                <textarea
                  v-model="q.content"
                  rows="4"
                  class="w-full border border-gray-200 rounded-xl px-4 py-2.5 text-sm bg-white focus:outline-none focus:border-primary"
                  placeholder="完整题干 / 文章 / 翻译原文 / 作文题..."
                ></textarea>
              </div>
              <div>
                <label class="text-xs text-gray-500 block mb-1.5">选项（每行一条，或用竖线 | 分隔）</label>
                <textarea
                  v-model="q.options"
                  rows="3"
                  class="w-full border border-gray-200 rounded-xl px-4 py-2.5 text-sm bg-white focus:outline-none focus:border-primary"
                  placeholder="A) ...&#10;B) ...&#10;C) ...&#10;D) ..."
                ></textarea>
              </div>
              <div class="grid grid-cols-2 gap-4">
                <div>
                  <label class="text-xs text-gray-500 block mb-1.5">标准答案</label>
                  <input
                    type="text"
                    v-model="q.answer"
                    class="w-full border border-gray-200 rounded-xl px-4 py-2 text-sm bg-white focus:outline-none focus:border-primary"
                    placeholder="如：B / H / 范文参考"
                  />
                </div>
                <div>
                  <label class="text-xs text-gray-500 block mb-1.5">知识点/来源</label>
                  <input
                    type="text"
                    :value="q.knowledgePoint || q.source || ''"
                    @input="onKpSrcInput($event, q)"
                    @blur="syncKpSrc($event, q)"
                    class="w-full border border-gray-200 rounded-xl px-4 py-2 text-sm bg-white focus:outline-none focus:border-primary"
                    placeholder="如：细节题 / 主旨题 / 2024年12月六级真题"
                  />
                </div>
              </div>
              <div>
                <label class="text-xs text-gray-500 block mb-1.5">题目解析</label>
                <textarea
                  v-model="q.analysis"
                  rows="2"
                  class="w-full border border-gray-200 rounded-xl px-4 py-2.5 text-sm bg-white focus:outline-none focus:border-primary"
                  placeholder="解题思路、易错点、参考范文等..."
                ></textarea>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 个人素材库 -->
      <div class="bg-white rounded-card shadow-soft overflow-hidden">
        <div class="px-6 py-5 border-b border-gray-100 flex items-center justify-between">
          <div class="font-medium text-gray-800 text-lg">个人素材库</div>
          <div class="flex items-center gap-4">
            <div class="flex bg-gray-100 rounded-full p-1">
              <button
                v-for="s in statusFilters"
                :key="s.key"
                @click="materialStatus = s.key"
                :class="[
                  'px-4 py-1.5 text-xs rounded-full transition-colors',
                  materialStatus === s.key
                    ? 'bg-white shadow-sm text-primary font-medium'
                    : 'text-gray-500 hover:text-gray-700'
                ]"
              >{{ s.label }}</button>
            </div>
            <div class="relative">
              <input
                type="text"
                v-model="materialKeyword"
                placeholder="搜索试题"
                class="border border-gray-200 rounded-xl pl-10 pr-4 py-2 text-sm w-48 focus:outline-none focus:border-primary bg-gray-50"
              >
              <i class="fas fa-search absolute left-3.5 top-1/2 -translate-y-1/2 text-gray-400"></i>
            </div>
          </div>
        </div>

        <table class="w-full">
          <thead class="bg-gray-50/50">
            <tr>
              <th class="text-left px-6 py-4 text-xs font-medium text-gray-500">试题内容</th>
              <th class="text-left px-6 py-4 text-xs font-medium text-gray-500">题型</th>
              <th class="text-left px-6 py-4 text-xs font-medium text-gray-500">提交时间</th>
              <th class="text-left px-6 py-4 text-xs font-medium text-gray-500">审核状态</th>
              <th class="text-left px-6 py-4 text-xs font-medium text-gray-500">操作</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr
              v-for="item in filteredMaterials"
              :key="item.id"
              class="hover:bg-blue-50/30 transition-colors"
            >
              <td class="px-6 py-4 text-sm max-w-md truncate text-gray-700">
                {{ item.content }}
              </td>
              <td class="px-6 py-4 text-sm">
                <span class="px-3 py-1 text-xs rounded-full bg-primary-light text-primary">{{ item.category }}</span>
              </td>
              <td class="px-6 py-4 text-sm text-gray-500">{{ item.submitTime }}</td>
              <td class="px-6 py-4">
                <span
                  :class="[
                    'px-3 py-1 text-xs rounded-full',
                    statusClass[item.status]
                  ]"
                >{{ statusText[item.status] }}</span>
              </td>
              <td class="px-6 py-4 text-sm">
                <button v-if="item.status === 'rejected'" class="text-primary hover:underline mr-4 font-medium" @click="viewMaterial(item)">查看原因</button>
                <button v-else class="text-primary hover:underline mr-4 font-medium" @click="viewMaterial(item)">查看</button>
                <button
                  v-if="item.status === 'rejected'"
                  class="text-warning hover:underline mr-4"
                  @click="editMaterial(item)"
                >修改重提</button>
                <button v-else class="text-gray-500 hover:text-primary mr-4" @click="editMaterial(item)">编辑</button>
                <button class="text-red-500 hover:text-red-700" @click="deleteMaterial(item)">
                  <i class="fas fa-trash mr-1"></i>删除
                </button>
              </td>
            </tr>
          </tbody>
        </table>

        <!-- 分页 -->
        <div class="px-6 py-5 border-t border-gray-100 flex justify-between items-center">
          <span class="text-sm text-gray-500">共 {{ filteredMaterials.length }} 条记录</span>
          <div class="inline-flex items-center gap-2">
            <button class="w-8 h-8 rounded-xl border border-gray-200 text-gray-400 text-xs bg-white"><i class="fas fa-angle-left"></i></button>
            <button class="w-8 h-8 rounded-xl bg-primary text-white text-xs shadow-sm">1</button>
            <button class="w-8 h-8 rounded-xl border border-gray-200 text-gray-600 text-xs bg-white hover:border-primary hover:text-primary">2</button>
            <button class="w-8 h-8 rounded-xl border border-gray-200 text-gray-600 text-xs bg-white hover:border-primary hover:text-primary">3</button>
            <button class="w-8 h-8 rounded-xl border border-gray-200 text-gray-600 text-xs bg-white hover:border-primary hover:text-primary"><i class="fas fa-angle-right"></i></button>
          </div>
        </div>
      </div>
    </div>

    <!-- 子面板3：组卷配置 -->
    <div v-show="activeTab === 'compose'" class="lib-tab-panel">
      <div class="mb-6 flex items-center justify-between">
        <div>
          <h2 class="text-xl font-bold text-gray-800 mb-1">智能组卷</h2>
          <p class="text-sm text-gray-500">自定义题型、考点与难度，快速生成专属模拟试卷</p>
        </div>
        <div class="flex gap-3">
          <button class="border border-gray-200 bg-white px-5 py-2.5 rounded-xl text-sm hover:border-blue-500 hover:text-blue-600 transition-colors">
            <i class="fas fa-download mr-1"></i>导出试卷
          </button>
          <button class="btn-primary px-5 py-2.5 rounded-xl text-sm font-medium" @click="saveTemplate">
            <i class="fas fa-save mr-1"></i>保存组卷模板
          </button>
        </div>
      </div>

      <!-- 模式切换卡片 -->
      <div class="bg-white rounded-3xl shadow-sm p-4 flex gap-4 mb-6">
        <button
          @click="composeMode = 'auto'; autoModeFirstEnter = true"
          :class="[
            'w-[180px] h-[60px] rounded-xl transition-all',
            composeMode === 'auto'
              ? 'border-2 border-blue-500 text-blue-600 bg-blue-50'
              : 'border border-gray-200 text-gray-500 bg-white hover:border-gray-300'
          ]"
        >
          <i class="fas fa-wand-magic-sparkles"></i><br>
          智能组卷
        </button>
        <button
          @click="composeMode = 'manual'; loadManualQuestionPage()"
          :class="[
            'w-[180px] h-[60px] rounded-xl transition-all',
            composeMode === 'manual'
              ? 'border-2 border-blue-500 text-blue-600 bg-blue-50'
              : 'border border-gray-200 text-gray-500 bg-white hover:border-gray-300'
          ]"
        >
          <i class="fas fa-hand-pointer"></i><br>
          手动选题
        </button>
      </div>

      <!-- ========== 智能填充模式 ========== -->
      <div v-if="composeMode === 'auto'">
        <div class="grid grid-cols-12 gap-6">
          <!-- 左侧组卷设置 -->
          <div class="col-span-5 space-y-6">
            <!-- 基础配置 -->
            <div class="bg-white rounded-3xl shadow-sm p-6">
              <h3 class="font-medium mb-4 text-gray-800">基础配置</h3>
              <div class="space-y-4">
                <div>
                  <label class="block text-sm text-gray-600 mb-2">试卷名称</label>
                  <input
                    type="text"
                    v-model="paperConfig.title"
                    class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-blue-500 bg-gray-50"
                  >
                </div>
                <div class="grid grid-cols-2 gap-4">
                  <div>
                    <label class="block text-sm text-gray-600 mb-2">考试类型</label>
                    <select
                      v-model="paperConfig.examType"
                      class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-blue-500 bg-gray-50"
                    >
                      <option value="六级">六级</option>
                      <option value="四级">四级</option>
                    </select>
                  </div>
                  <div>
                    <label class="block text-sm text-gray-600 mb-2">难度区间</label>
                    <select
                      v-model="paperConfig.difficulty"
                      class="w-full border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-blue-500 bg-gray-50"
                    >
                      <option value="中等难度">中等难度</option>
                      <option value="简单">简单</option>
                      <option value="困难">困难</option>
                    </select>
                  </div>
                </div>
              </div>
            </div>
            <!-- 题型题量配置 -->
            <div class="bg-white rounded-3xl shadow-sm p-6">
              <div class="flex items-center justify-between mb-4">
                <h3 class="font-medium text-gray-800">题型题量配置</h3>
                <span class="text-xs text-gray-400">总分：{{ totalScore }} 分</span>
              </div>
              <div class="space-y-4">
                <div
                  v-for="(t, idx) in questionTypes"
                  :key="idx"
                  class="flex items-center gap-4"
                >
                  <span class="w-20 text-sm text-gray-700">{{ t.name }}</span>
                  <input
                    type="number"
                    v-model.number="t.count"
                    min="0"
                    class="w-20 border border-gray-200 rounded-xl px-3 py-2 text-sm text-center focus:outline-none focus:border-blue-500 bg-gray-50"
                  >
                  <span class="text-xs text-gray-500">题</span>
                  <span class="text-xs text-gray-400 ml-auto">{{ t.scoreText }}</span>
                </div>
              </div>
            </div>
            <!-- 考点范围 -->
            <div class="bg-white rounded-3xl shadow-sm p-6">
              <h3 class="font-medium mb-4 text-gray-800">考点范围</h3>
              <div class="flex flex-wrap gap-2">
                <span
                  v-for="point in examPoints"
                  :key="point"
                  @click="togglePoint(point)"
                  :class="[
                    'px-4 py-1.5 text-xs rounded-full cursor-pointer transition-colors',
                    selectedPoints.includes(point)
                      ? 'bg-blue-50 text-blue-600'
                      : 'bg-gray-100 text-gray-500 hover:bg-blue-50 hover:text-blue-600'
                  ]"
                >
                  {{ point }} {{ selectedPoints.includes(point) ? '✓' : '' }}
                </span>
              </div>
            </div>
          </div>
          <!-- 右侧实时预览 -->
          <div class="col-span-7">
            <div class="bg-white rounded-3xl shadow-sm p-6 h-full flex flex-col">
              <div class="flex items-center justify-between mb-6">
                <h3 class="font-medium text-gray-800">试卷实时预览</h3>
                <button class="text-xs text-blue-600 hover:underline font-medium" @click="reshuffle">
                  <i class="fas fa-sync-alt mr-1"></i>重新抽题
                </button>
              </div>

              <div class="border border-gray-100 rounded-2xl p-8 bg-gray-50/30 flex-1 overflow-y-auto">
                <div class="text-center mb-8 pb-6 border-b border-gray-200">
                  <h4 class="text-xl font-bold text-gray-800 mb-2">{{ paperConfig.title }}</h4>
                  <p class="text-xs text-gray-500">考试时间：40分钟 ｜ 满分：248.5分</p>
                </div>
                <div class="mb-8">
                  <div class="text-sm font-medium mb-4 text-gray-800">Part Ⅰ Reading Comprehension (25%)</div>
                  <div class="space-y-4 text-sm">
                    <div class="text-gray-700">
                      1. What is the main purpose of the first paragraph?
                      <div class="mt-2 text-gray-500 text-xs pl-6 leading-relaxed">
                        A) ... <br>
                        B) ... <br>
                        C) ... <br>
                        D) ...
                      </div>
                    </div>
                    <div class="text-gray-700">
                      2. The word "unprecedented" in Line 3 is closest in meaning to ______.
                      <div class="mt-2 text-gray-500 text-xs pl-6 leading-relaxed">
                        A) ... <br>
                        B) ... <br>
                        C) ... <br>
                        D) ...
                      </div>
                    </div>
                    <div class="text-gray-400 text-xs">... 共 {{ questionTypes[1].count }} 道仔细阅读题</div>
                  </div>
                </div>
                <div class="mb-8">
                  <div class="text-sm font-medium mb-4 text-gray-800">Part Ⅱ Information Matching (10%)</div>
                  <div class="text-gray-400 text-xs">共 {{ questionTypes[2].count }} 道信息匹配题，已自动抽取</div>
                </div>
                <div>
                  <div class="text-sm font-medium mb-4 text-gray-800">Part Ⅲ Translation (15%)</div>
                  <div class="text-gray-400 text-xs">共 {{ questionTypes[4].count }} 道段落翻译题，已自动抽取</div>
                </div>
              </div>
              <div class="mt-6 flex justify-end gap-3">
                <button class="px-5 py-2.5 border border-gray-200 rounded-xl text-sm text-gray-600 hover:border-blue-500 hover:text-blue-600 transition-colors bg-white">
                  在线模考
                </button>
                <button class="px-5 py-2.5 btn-primary rounded-xl text-sm font-medium" @click="generatePaper">
                  确认生成试卷
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- ========== 手动选题模式（design6 三栏布局） ========== -->
      <div v-else class="grid grid-cols-[250px_1fr_420px] gap-5">
        <!-- 左：题库筛选 -->
        <section class="bg-white rounded-3xl shadow-sm p-5 h-fit">
          <h3 class="font-bold mb-4">题库筛选</h3>

          <label class="block text-sm text-gray-600 mb-2">考试类型</label>
          <select
            v-model="manualExamType"
            class="w-full border border-gray-200 rounded-xl p-2.5 mb-5 text-sm focus:outline-none focus:border-blue-500"
          >
            <option :value="2">六级</option>
            <option :value="1">四级</option>
          </select>

          <label class="block text-sm text-gray-600 mb-2">题型</label>
          <div class="space-y-2 mt-2 mb-5">
            <label class="flex items-center gap-2 text-sm cursor-pointer">
              <input type="checkbox" v-model="manualCategories" value="仔细阅读" class="accent-blue-600">
              阅读理解
            </label>
            <label class="flex items-center gap-2 text-sm cursor-pointer">
              <input type="checkbox" v-model="manualCategories" value="听力" class="accent-blue-600">
              听力
            </label>
            <label class="flex items-center gap-2 text-sm cursor-pointer">
              <input type="checkbox" v-model="manualCategories" value="翻译" class="accent-blue-600">
              翻译
            </label>
            <label class="flex items-center gap-2 text-sm cursor-pointer">
              <input type="checkbox" v-model="manualCategories" value="作文" class="accent-blue-600">
              作文
            </label>
          </div>

          <hr class="my-5">

          <label class="block text-sm text-gray-600 mb-2">难度</label>
          <div class="flex flex-wrap gap-2 mt-3">
            <button
              v-for="d in manualDifficultyOptions"
              :key="d.value"
              @click="manualDifficulty = d.value"
              :class="[
                'px-3 py-1 rounded-full text-sm transition-colors',
                manualDifficulty === d.value
                  ? 'bg-blue-50 text-blue-600'
                  : 'border border-gray-200 text-gray-600 hover:border-blue-400'
              ]"
            >{{ d.label }}</button>
          </div>

          <hr class="my-5">

          <label class="block text-sm text-gray-600 mb-2">知识点</label>
          <div class="flex flex-wrap gap-2 mt-3">
            <span
              v-for="p in manualKnowledgePoints"
              :key="p"
              @click="toggleManualKnowledge(p)"
              :class="[
                'px-3 py-1 rounded-full text-xs cursor-pointer transition-colors',
                manualSelectedKnowledge.includes(p)
                  ? 'bg-blue-50 text-blue-600'
                  : 'bg-gray-100 text-gray-600 hover:bg-blue-50 hover:text-blue-600'
              ]"
            >{{ p }}{{ manualSelectedKnowledge.includes(p) ? ' ✓' : '' }}</span>
          </div>

          <div class="mt-6 space-y-2">
            <input
              type="text"
              v-model="manualKeyword"
              placeholder="搜索题目关键词"
              class="w-full border border-gray-200 rounded-xl px-3 py-2 text-sm focus:outline-none focus:border-blue-500"
              @keyup.enter="loadManualQuestionPage(1)"
            >
            <button
              class="w-full btn-primary py-2 rounded-xl text-sm"
              @click="loadManualQuestionPage(1)"
            >
              <i class="fas fa-search mr-1"></i>应用筛选条件
            </button>
          </div>
        </section>

        <!-- 中：题目列表卡片 -->
        <section>
          <div class="bg-white rounded-3xl shadow-sm p-4 mb-4 flex justify-between items-center">
            <div>
              <h2 class="font-bold">{{ manualExamType === 1 ? '四级' : '六级' }}阅读题库</h2>
              <p class="text-gray-400 text-sm mt-1">共{{ manualTotalCount }}道题 · 已选 {{ manualSelectedQuestionIds.length }} 题</p>
            </div>
            <div class="flex gap-2">
              <button
                class="border border-gray-200 bg-white text-gray-600 px-4 py-2 rounded-lg text-sm hover:border-blue-500 hover:text-blue-600 transition-colors"
                @click="batchAddAll"
                :disabled="!manualQuestionList.length"
              >批量加入当前页</button>
              <button
                class="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm hover:bg-blue-700 transition-colors"
                @click="batchAddAll"
              >
                批量加入
              </button>
            </div>
          </div>

          <div class="space-y-4 max-h-[75vh] overflow-y-auto pr-2">
            <div
              v-for="(q, idx) in manualQuestionList"
              :key="q.id"
              class="bg-white rounded-3xl shadow-sm p-5 border border-gray-100 hover:border-blue-200 transition-colors"
            >
              <div class="flex justify-between items-start gap-4">
                <div class="flex-1 min-w-0">
                  <h3 class="font-bold text-gray-800 leading-7">
                    <span class="text-gray-400 font-normal mr-2">{{ (manualPage.current - 1) * manualPage.size + idx + 1 }}.</span>
                    {{ q.title || q.content || '题目内容' }}
                  </h3>
                  <p class="text-gray-500 text-sm mt-3">
                    {{ q.category ? (q.category === '仔细阅读' ? 'Part I Reading Comprehension' : q.category) : 'Section A' }}
                  </p>
                  <div class="mt-3 flex gap-2 flex-wrap">
                    <span class="px-2 py-1 bg-blue-50 text-blue-600 rounded text-xs">
                      {{ q.category || '阅读理解' }}
                    </span>
                    <span
                      :class="[
                        'px-2 py-1 rounded text-xs',
                        q.difficulty === 1 ? 'bg-green-50 text-green-600' :
                        q.difficulty === 3 ? 'bg-red-50 text-red-500' :
                        'bg-gray-100 text-gray-600'
                      ]"
                    >
                      {{ q.difficulty === 1 ? '简单' : q.difficulty === 3 ? '困难' : '中等' }}
                    </span>
                    <span v-if="q.score" class="px-2 py-1 bg-purple-50 text-purple-600 rounded text-xs">
                      {{ q.score }}分
                    </span>
                  </div>
                </div>
                <button
                  v-if="!isManualSelected(q.id)"
                  class="border border-blue-200 text-blue-600 px-4 py-2 rounded-lg hover:bg-blue-50 whitespace-nowrap transition-colors"
                  @click="addToManualPaper(q)"
                >
                  加入试卷
                </button>
                <button
                  v-else
                  class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 whitespace-nowrap transition-colors"
                  @click="removeFromManualPaper(q.id)"
                >
                  已加入
                </button>
              </div>
            </div>
          </div>

          <!-- 分页 -->
          <div class="flex justify-center mt-6">
            <div class="inline-flex items-center gap-2">
              <button
                class="w-9 h-9 rounded-xl border border-gray-200 text-gray-400 text-sm bg-white disabled:opacity-50"
                :disabled="manualPage.current <= 1"
                @click="loadManualQuestionPage(manualPage.current - 1)"
              >
                <i class="fas fa-angle-left"></i>
              </button>
              <button
                v-for="p in manualVisiblePages"
                :key="p"
                :class="[
                  'w-9 h-9 rounded-xl text-sm transition-colors',
                  manualPage.current === p
                    ? 'bg-blue-600 text-white shadow-md'
                    : 'border border-gray-200 text-gray-600 bg-white hover:border-blue-500 hover:text-blue-600'
                ]"
                @click="typeof p === 'number' && loadManualQuestionPage(p)"
              >{{ p === '...' ? '...' : p }}</button>
              <button
                class="w-9 h-9 rounded-xl border border-gray-200 text-gray-600 text-sm bg-white hover:border-blue-500 hover:text-blue-600 disabled:opacity-50"
                :disabled="manualPage.current >= manualPage.pages"
                @click="loadManualQuestionPage(manualPage.current + 1)"
              >
                <i class="fas fa-angle-right"></i>
              </button>
            </div>
          </div>
        </section>

        <!-- 右：试卷预览 -->
        <section class="bg-white rounded-3xl shadow-sm p-5 h-fit sticky top-2">
          <div class="flex justify-between items-center">
            <h3 class="font-bold">试卷预览</h3>
            <span class="text-blue-600 text-sm font-medium">已选 {{ manualSelectedQuestionIds.length }}题</span>
          </div>

          <div class="mt-5 border border-gray-200 rounded-xl p-5 h-[560px] overflow-auto">
            <div class="mb-5">
              <input
                type="text"
                v-model="manualPaperTitle"
                class="w-full text-center font-bold text-lg border border-gray-200 rounded-xl px-3 py-3 focus:outline-none focus:border-blue-500"
                placeholder="试卷名称"
              >
            </div>

            <hr class="my-4">

            <div v-if="manualSelectedQuestions.length === 0" class="py-20 text-center text-gray-400">
              <i class="fas fa-inbox text-4xl mb-4 opacity-50"></i>
              <p class="text-sm">还未添加题目<br>请从左侧题库选择题目加入试卷</p>
            </div>

            <template v-else>
              <h4 class="font-bold mb-5 text-gray-700">Part I Reading Comprehension</h4>
              <div v-for="(sq, idx) in manualSelectedQuestions" :key="sq.id" class="mb-5 group">
                <div class="flex justify-between items-start gap-2">
                  <p class="text-sm leading-7 text-gray-700 flex-1">
                    <b class="text-gray-800">{{ idx + 1 }}.</b>
                    {{ sq.title || sq.content || '题目内容' }}
                  </p>
                  <button
                    class="text-xs text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity whitespace-nowrap pt-1"
                    @click="removeFromManualPaper(sq.id)"
                  >
                    <i class="fas fa-times mr-1"></i>移除
                  </button>
                </div>
                <p class="text-gray-400 text-xs mt-2 pl-5 leading-relaxed">
                  <template v-if="sq.options">
                    <span v-for="(op, opi) in parseOptions(sq.options)" :key="opi">
                      {{ ['A','B','C','D','E'][opi] }}. {{ op }}<br>
                    </span>
                  </template>
                  <template v-else>A) ...<br>B) ...<br>C) ...<br>D) ...</template>
                </p>
                <hr class="my-4">
              </div>
            </template>
          </div>

          <div class="mt-4 flex gap-2">
            <button
              class="flex-1 border border-gray-200 text-gray-500 py-3 rounded-xl text-sm hover:border-red-300 hover:text-red-500 transition-colors"
              :disabled="!manualSelectedQuestionIds.length"
              @click="clearManualSelection"
            >
              <i class="fas fa-trash mr-1"></i>清空已选
            </button>
          </div>

          <button
            class="mt-3 w-full bg-blue-600 hover:bg-blue-700 text-white py-3.5 rounded-xl font-medium transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
            :disabled="!manualSelectedQuestionIds.length"
            @click="confirmGenerateManualPaper"
          >
            {{ generatingManual ? '生成中...' : '生成试卷' }}
          </button>
        </section>
      </div>
    </div>

    <!-- 隐藏的文件选择器 -->
    <input
      ref="imgFileInput"
      type="file"
      accept="image/*"
      multiple
      class="hidden"
      @change="onImageFilesSelected"
    />
    <input
      ref="docFileInput"
      type="file"
      accept=".pdf,.doc,.docx,.txt"
      multiple
      class="hidden"
      @change="onDocFilesSelected"
    />
    <input
      ref="cameraFileInput"
      type="file"
      accept="image/*"
      capture="environment"
      class="hidden"
      @change="onCameraFileSelected"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  getComposeQuestionPage,
  getMyUploaded,
  saveQuestion,
  deleteQuestion,
  getQuestion,
  uploadQuestionImage,
  uploadQuestionDocFile,
  batchSaveQuestions,
  type Question
} from '@/api/question'
import { composeManualPaper } from '@/api/paper'

function toast(msg: string) {
  const el = document.createElement('div')
  el.className = 'fixed top-5 left-1/2 -translate-x-1/2 z-50 bg-white shadow-dropdown px-6 py-3 rounded-xl border border-gray-100 text-sm text-gray-700'
  el.style.animation = 'fadeIn 0.2s ease-out'
  el.textContent = msg
  document.body.appendChild(el)
  setTimeout(() => el.remove(), 2500)
}

const tabs = [
  { key: 'question', label: '线上题库', icon: 'fas fa-book' },
  { key: 'upload', label: '试题入库', icon: 'fas fa-cloud-upload-alt' },
  { key: 'compose', label: '组卷配置', icon: 'fas fa-cogs' }
]
const activeTab = ref('question')

// ========== 子模块1：线上题库 ==========
const examMode = ref<'list' | 'exam'>('list')
const activeCategory = ref('all')
const paperCategories = [
  { key: 'cet', label: '四六级', count: 56 },
  { key: 'kaoyan', label: '考研英语', count: 24 },
  { key: 'ielts', label: '雅思', count: 18 },
  { key: 'toefl', label: '托福', count: 15 },
  { key: 'special', label: '专项训练', count: 15 }
]
const filterExamType = ref('')
const filterYear = ref('')
const filterQType = ref('')
const filterStatus = ref('')
const filterKeyword = ref('')

type PaperTag = { text: string; style: string }
type PaperStat = { label: string; value: string | number }
interface PaperItem {
  id: number
  category: string
  examType: string
  year: string
  qtype: string
  status: 'doing' | 'done' | 'none'
  title: string
  updateText: string
  tags: PaperTag[]
  borderColor: string
  coverGradient: string
  coverIcon: string
  coverLabel1: string
  coverLabel2: string
  stat1?: PaperStat
  stat2?: PaperStat
  stat3?: PaperStat
  stat4?: PaperStat
  progress?: number
  simpleDesc?: string
  statusBtn?: string
  secondaryBtn?: string
}

const papers = ref<PaperItem[]>([
  {
    id: 1, category: 'cet', examType: '四六级', year: '2024', qtype: '真题', status: 'doing',
    title: '2024年12月大学英语六级真题', updateText: '最近更新',
    tags: [
      { text: '真题', style: 'bg-blue-50 text-blue-600' },
      { text: '英语六级', style: 'bg-gray-100 text-gray-600' },
      { text: '120分钟', style: 'bg-gray-100 text-gray-600' }
    ],
    borderColor: '#3B82F6', coverGradient: 'linear-gradient(135deg,#3B82F6,#93C5FD)',
    coverIcon: 'fas fa-book', coverLabel1: 'CET-6', coverLabel2: '2024',
    stat1: { label: '题数', value: 30 }, stat2: { label: '总分', value: 710 },
    stat3: { label: '练习人数', value: 5234 }, stat4: { label: '正确率', value: '72%' },
    progress: 72, statusBtn: '继续考试', secondaryBtn: '查看详情'
  },
  {
    id: 2, category: 'cet', examType: '四六级', year: '2024', qtype: '模拟题', status: 'done',
    title: '2024年6月大学英语四级考试真题', updateText: '',
    tags: [
      { text: '已完成', style: 'bg-green-50 text-green-600' },
      { text: '模拟题', style: 'bg-gray-100 text-gray-600' }
    ],
    borderColor: '#22C55E', coverGradient: 'linear-gradient(135deg,#4ADE80,#86EFAC)',
    coverIcon: 'fas fa-file-lines', coverLabel1: 'CET-4', coverLabel2: '2024',
    stat1: { label: '题数', value: 30 }, stat2: { label: '时间', value: '120分钟' },
    stat3: { label: '练习', value: '3260人' }, stat4: { label: '正确率', value: '85%' },
    statusBtn: '重新练习'
  },
  {
    id: 3, category: 'kaoyan', examType: '考研', year: '2025', qtype: '真题', status: 'none',
    title: '2025考研英语专项训练卷', updateText: '',
    tags: [
      { text: '专项训练', style: 'bg-gray-100 text-gray-600' },
      { text: '困难', style: 'bg-gray-100 text-gray-600' }
    ],
    borderColor: '#FB923C', coverGradient: 'linear-gradient(135deg,#FB923C,#FDBA74)',
    coverIcon: 'fas fa-graduation-cap', coverLabel1: '考研英语', coverLabel2: '2025',
    simpleDesc: '共50题 &nbsp;&nbsp; 90分钟 &nbsp;&nbsp; 未开始',
    statusBtn: '开始考试'
  }
])

const filteredPapers = computed(() => {
  let list = papers.value
  if (activeCategory.value !== 'all') list = list.filter(p => p.category === activeCategory.value)
  if (filterExamType.value) list = list.filter(p => p.examType === filterExamType.value)
  if (filterYear.value) list = list.filter(p => p.year === filterYear.value)
  if (filterQType.value) list = list.filter(p => p.qtype === filterQType.value)
  if (filterStatus.value) list = list.filter(p => p.status === filterStatus.value)
  if (filterKeyword.value.trim()) {
    const kw = filterKeyword.value.trim().toLowerCase()
    list = list.filter(p => p.title.toLowerCase().includes(kw))
  }
  return list
})
function startExam(paper: PaperItem) {
  currentPaper.title = paper.title
  examMode.value = 'exam'
}
function backToPaperList() { examMode.value = 'list' }

const currentPaper = reactive({ title: '2024年12月大学英语六级真题' })
const timer = ref(25 * 60 + 18)
let timerInterval: any = null

const currentQuestions = ref([
  { id: 1, num: 46, stem: 'What is the main idea of the first paragraph?', options: [
    'Traditional classrooms have been completely replaced by online learning.',
    'Digital transformation has greatly changed higher education delivery.',
    'Online courses are more expensive than traditional education.',
    'Most students prefer face-to-face learning environments.'
  ]},
  { id: 2, num: 47, stem: 'According to proponents, what is a key advantage of digital learning tools?', options: [
    'They guarantee higher test scores.',
    'They reduce the cost of education significantly.',
    'They allow students to learn at their own pace.',
    'They eliminate the need for teachers entirely.'
  ]},
  { id: 3, num: 48, stem: 'What do critics say about fully online courses?', options: [
    'They are too expensive for most students.',
    'Students score 5-10% lower on standardized tests.',
    'They offer too much flexibility.',
    'They have outdated course materials.'
  ]}
])
const currentQuestionIndex = ref(0)
const answers = reactive<Record<number, number>>({ 1: 1 })
const totalQuestions = 30

function formatTime(sec: number) {
  const m = Math.floor(sec / 60).toString().padStart(2, '0')
  const s = (sec % 60).toString().padStart(2, '0')
  return `${m}:${s}`
}
function selectOption(qid: number, optIdx: number) { answers[qid] = optIdx }
function prevQuestion() { if (currentQuestionIndex.value > 0) currentQuestionIndex.value-- }
function nextQuestion() { if (currentQuestionIndex.value < currentQuestions.value.length - 1) currentQuestionIndex.value++ }
function jumpToQuestion(idx: number) { if (idx >= 0 && idx < currentQuestions.value.length) currentQuestionIndex.value = idx }
function getAnswerCardClass(idx: number) {
  const q = currentQuestions.value[idx]
  if (!q) return 'bg-white border border-gray-200 text-gray-600 hover:border-primary'
  if (answers[q.id] !== undefined) {
    if (idx === currentQuestionIndex.value) return 'bg-primary text-white shadow-md ring-2 ring-primary/30'
    return 'bg-primary text-white shadow-sm'
  }
  if (idx === currentQuestionIndex.value) return 'bg-white border-2 border-primary text-primary'
  return 'bg-white border border-gray-200 text-gray-600 hover:border-primary'
}
const answeredCount = computed(() => currentQuestions.value.filter(q => answers[q.id] !== undefined).length)

function handleSubmit() {
  if (confirm(`已答 ${answeredCount.value} / ${totalQuestions} 题，确定交卷吗？`)) {
    toast('交卷成功，正在批改...')
  }
}

// ========== 子模块2：试题入库 ==========
const uploadChannels = [
  { key: 'image', title: '图片批量入库', desc: '上传试卷图片，OCR自动识别拆分+直接入库', icon: 'fas fa-file-image' },
  { key: 'doc', title: '文档导入入库', desc: '支持Word/PDF文档模板解析+直接入库', icon: 'fas fa-file-word' },
  { key: 'manual', title: '手动单题录入', desc: '表单填写单道试题详细信息（可编辑识别结果）', icon: 'fas fa-edit' },
  { key: 'camera', title: '拍照快速入库', desc: '即时拍摄单题快速上传识别+自动入库', icon: 'fas fa-camera' }
]
const imgFileInput = ref<HTMLInputElement | null>(null)
const docFileInput = ref<HTMLInputElement | null>(null)
const cameraFileInput = ref<HTMLInputElement | null>(null)
const libraryUploading = ref(false)
const uploadProgress = ref(0)
const uploadTotal = ref(0)
const lastUploadMessage = ref('')
const lastSavedQuestions = ref<Question[]>([])

function handleUpload(key: string) {
  if (key === 'image') imgFileInput.value?.click()
  else if (key === 'camera') cameraFileInput.value?.click()
  else if (key === 'doc') docFileInput.value?.click()
  else if (key === 'manual') {
    const empty: Question = {
      id: 0 as any, type: 'reading', category: '仔细阅读', examType: 2, title: '', knowledgePoint: '',
      content: '', options: '', answer: '', analysis: '', difficulty: 2,
      source: '手动录入', score: 14.2, status: 1, userId: 1
    }
    lastSavedQuestions.value = [empty, ...lastSavedQuestions.value]
    toast('已新增一道空白题卡片，请填写后点击【重新保存编辑项】')
  }
}

async function onImageFilesSelected(e: Event) {
  const files = (e.target as HTMLInputElement).files
  if (!files || files.length === 0) return
  await runMultiImageUpload(Array.from(files), 'image')
  ;(e.target as HTMLInputElement).value = ''
}

async function onCameraFileSelected(e: Event) {
  const files = (e.target as HTMLInputElement).files
  if (!files || files.length === 0) return
  await runMultiImageUpload([files[0]], 'camera')
  ;(e.target as HTMLInputElement).value = ''
}

async function onDocFilesSelected(e: Event) {
  const files = (e.target as HTMLInputElement).files
  if (!files || files.length === 0) return
  libraryUploading.value = true
  uploadTotal.value = files.length
  uploadProgress.value = 0
  let totalAdded = 0
  const merged: Question[] = []
  try {
    for (let i = 0; i < files.length; i++) {
      uploadProgress.value = i + 1
      const f = files[i]
      try {
        const res = await uploadQuestionDocFile(f)
        lastUploadMessage.value = res.message || ''
        if (res.data?.savedQuestions?.length) {
          merged.push(...res.data.savedQuestions as Question[])
          totalAdded += res.data.savedQuestions.length
        }
        toast(`${f.name}：${res.data?.message || res.message || '解析完成'}`)
      } catch (err: any) {
        toast(`${f.name} 上传失败：${err?.message || err}`)
      }
    }
    if (merged.length) {
      lastSavedQuestions.value = [...merged, ...lastSavedQuestions.value]
      prependToMaterials(merged)
      toast(`文档批量入库完成：共新增入库 ${totalAdded} 道题目`)
    }
  } finally {
    libraryUploading.value = false
    uploadProgress.value = 0
    uploadTotal.value = 0
  }
}

async function runMultiImageUpload(files: File[], mode: 'image' | 'camera') {
  libraryUploading.value = true
  uploadTotal.value = files.length
  uploadProgress.value = 0
  let totalAdded = 0
  const merged: Question[] = []
  try {
    for (let i = 0; i < files.length; i++) {
      uploadProgress.value = i + 1
      const f = files[i]
      try {
        const res = await uploadQuestionImage(f)
        lastUploadMessage.value = res.message || ''
        if (res.data?.savedQuestions?.length) {
          merged.push(...res.data.savedQuestions as Question[])
          totalAdded += res.data.savedQuestions.length
        }
        toast(`${mode === 'camera' ? '拍照' : '图片'}识别：${res.data?.message || res.message || '完成'}`)
      } catch (err: any) {
        toast(`${f.name} 识别失败：${err?.message || err}`)
      }
    }
    if (merged.length) {
      lastSavedQuestions.value = [...merged, ...lastSavedQuestions.value]
      prependToMaterials(merged)
      toast(`${mode === 'camera' ? '拍照快速入库' : '图片批量入库'}完成：共识别入库 ${totalAdded} 道题目`)
    } else {
      toast('未识别出可入库题目，请检查图片清晰度或题目排版')
    }
  } finally {
    libraryUploading.value = false
    uploadProgress.value = 0
    uploadTotal.value = 0
  }
}

function removeFromSavedList(idx: number) {
  lastSavedQuestions.value.splice(idx, 1)
}

function onKpSrcInput(e: Event, q: Question) {
  const v = (e.target as HTMLInputElement).value
  q.knowledgePoint = v
  q.source = v
}

function syncKpSrc(e: Event, q: Question) {
  const v = (e.target as HTMLInputElement).value
  q.knowledgePoint = v
  if (v && !q.source) q.source = v
}

async function confirmSaveBatch() {
  if (lastSavedQuestions.value.length === 0) {
    toast('暂无可保存项，请先上传图片或手动录入题目')
    return
  }
  const payload: Partial<Question>[] = lastSavedQuestions.value.map(q => ({
    ...q,
    id: (q.id && q.id > 0) ? q.id : undefined,
    title: q.title || firstLine(q.content || '', 220) || '未命名题目'
  }))
  libraryUploading.value = true
  try {
    const res = await batchSaveQuestions(payload)
    if (res.data?.savedQuestions?.length) {
      lastSavedQuestions.value = res.data.savedQuestions as Question[]
      prependToMaterials(res.data.savedQuestions as Question[])
    }
    toast(res.message || `已批量保存 ${res.data?.count ?? payload.length} 道题目`)
    await loadMyUploaded()
  } catch (err: any) {
    toast(`批量保存失败：${err?.message || err}`)
  } finally {
    libraryUploading.value = false
  }
}

function firstLine(s: string, max: number): string {
  if (!s) return ''
  let t = s.trim()
  const nl = t.indexOf('\n')
  if (nl > 0) t = t.substring(0, nl)
  return t.length <= max ? t : t.substring(0, max) + '...'
}

const statusFilters = [
  { key: 'all', label: '全部' },
  { key: 'pending', label: '待审核' },
  { key: 'approved', label: '已通过' },
  { key: 'rejected', label: '已退回' }
]
const materialStatus = ref('all')
const materialKeyword = ref('')

const statusText: Record<string, string> = {
  pending: '审核中',
  approved: '已通过',
  rejected: '已退回'
}
const statusClass: Record<string, string> = {
  pending: 'bg-warning/10 text-warning',
  approved: 'bg-success/10 text-success',
  rejected: 'bg-danger/10 text-danger'
}

interface MaterialRow {
  id: number
  content: string
  category: string
  submitTime: string
  status: 'pending' | 'approved' | 'rejected'
  answer?: string
  score?: number
}
const materials = ref<MaterialRow[]>([])

function prependToMaterials(newItems: Question[]) {
  const exist = new Set(materials.value.map(m => m.id))
  const added: MaterialRow[] = newItems
    .filter(q => q.id && !exist.has(q.id))
    .map(questionToMaterial)
  materials.value = [...added, ...materials.value]
}

function questionToMaterial(q: Question): MaterialRow {
  const status: 'approved' | 'pending' = (q.status ?? 1) >= 1 ? 'approved' : 'pending'
  return {
    id: q.id,
    content: (q.title || firstLine(q.content || '', 120) || '题目内容').replace(/\s+/g, ' '),
    category: q.category || '未知',
    submitTime: (q as any).createdAt ? new Date((q as any).createdAt).toLocaleString() : new Date().toLocaleString(),
    status,
    answer: q.answer || undefined,
    score: q.score || undefined
  }
}

const filteredMaterials = computed(() => {
  let list = materials.value
  if (materialStatus.value !== 'all') list = list.filter(m => m.status === materialStatus.value)
  if (materialKeyword.value.trim()) {
    const kw = materialKeyword.value.trim().toLowerCase()
    list = list.filter(m => m.content.toLowerCase().includes(kw)
      || m.category.toLowerCase().includes(kw)
      || (m.answer || '').toLowerCase().includes(kw))
  }
  return list
})

async function loadMyUploaded() {
  try {
    const res = await getMyUploaded()
    if (res.code === 200 && res.data) {
      materials.value = res.data.map(questionToMaterial)
    }
  } catch (e) {
    console.error('加载我的题目失败', e)
  }
}

async function viewMaterial(m: MaterialRow) {
  try {
    const found = lastSavedQuestions.value.find(q => q.id === m.id)
    if (found) {
      lastSavedQuestions.value = [found, ...lastSavedQuestions.value.filter(q => q.id !== m.id)]
      toast('已加载到上方编辑卡：可修改后点击【重新保存编辑项】')
      return
    }
    const detail = await getQuestion(m.id)
    if (detail.data) {
      lastSavedQuestions.value = [detail.data, ...lastSavedQuestions.value]
      toast('已加载详情到上方编辑卡')
    }
  } catch (e) {
    console.error(e)
    toast('加载题目详情失败，请重试')
  }
}
async function editMaterial(m: MaterialRow) { viewMaterial(m) }
async function deleteMaterial(m: MaterialRow) {
  if (!confirm(`确定要删除题目「${m.content.substring(0, 30)}${m.content.length > 30 ? '...' : ''}」吗？`)) return
  try {
    await deleteQuestion(m.id)
    materials.value = materials.value.filter(x => x.id !== m.id)
    lastSavedQuestions.value = lastSavedQuestions.value.filter(q => q.id !== m.id)
    toast('已删除')
  } catch (e: any) {
    toast(`删除失败：${e?.message || e}`)
  }
}

// ========== 子模块3：组卷配置 ==========
const composeMode = ref('auto')
const paperConfig = reactive({
  title: '六级阅读专项模拟卷（一）',
  examType: '六级',
  difficulty: '中等难度'
})
const questionTypes = reactive([
  { name: '听力理解', count: 25, perScore: 7.1, scoreText: '每题 7.1 分' },
  { name: '仔细阅读', count: 10, perScore: 14.2, scoreText: '每题 14.2 分' },
  { name: '信息匹配', count: 10, perScore: 7.1, scoreText: '每题 7.1 分' },
  { name: '选词填空', count: 10, perScore: 3.55, scoreText: '每题 3.55 分' },
  { name: '翻译', count: 1, perScore: 106.5, scoreText: '106.5 分' },
  { name: '作文', count: 1, perScore: 106.5, scoreText: '106.5 分' }
])
const totalScore = computed(() => Number(questionTypes.reduce((sum, t) => sum + t.count * t.perScore, 0).toFixed(1)))

const examPoints = ref(['细节题', '推理题', '主旨题', '态度题', '词汇题', '例证题'])
const selectedPoints = ref(['细节题', '推理题', '主旨题'])
function togglePoint(p: string) {
  const idx = selectedPoints.value.indexOf(p)
  if (idx >= 0) selectedPoints.value.splice(idx, 1)
  else selectedPoints.value.push(p)
}
function saveTemplate() { toast('组卷模板已保存') }
function reshuffle() { toast('正在重新抽题...') }
function generatePaper() {
  const total = questionTypes.reduce((s, t) => s + t.count, 0)
  toast(`试卷「${paperConfig.title}」生成成功，共 ${total} 题`)
}

// ========== 手动选题模式 ==========
const autoModeFirstEnter = ref(true)
const manualExamType = ref<number>(2)
const manualCategories = ref<string[]>(['仔细阅读'])
const manualDifficulty = ref<string>('medium')
const manualDifficultyOptions = [
  { value: 'easy', label: '简单' },
  { value: 'medium', label: '中等' },
  { value: 'hard', label: '困难' }
]
const manualKnowledgePoints = ref(['细节题', '推理题', '主旨题', '态度题', '词汇题', '例证题'])
const manualSelectedKnowledge = ref<string[]>(['细节题', '主旨题'])
const manualKeyword = ref('')
const manualQuestionList = ref<Question[]>([])
const manualTotalCount = ref<number>(0)
const manualPage = reactive({ current: 1, size: 10, total: 0, pages: 0 })
const manualSelectedQuestionIds = ref<number[]>([])
const manualSelectedQuestions = computed<Question[]>(() => {
  const map = new Map<number, Question>()
  manualQuestionList.value.forEach(q => map.set(q.id, q))
  return manualSelectedQuestionIds.value
    .map(id => map.get(id))
    .filter((q): q is Question => q !== undefined)
})
const manualPaperTitle = ref('')
const generatingManual = ref(false)

function toggleManualKnowledge(p: string) {
  const idx = manualSelectedKnowledge.value.indexOf(p)
  if (idx >= 0) manualSelectedKnowledge.value.splice(idx, 1)
  else manualSelectedKnowledge.value.push(p)
}

async function loadManualQuestionPage(page: number = 1) {
  manualPage.current = page
  try {
    const params: any = {
      current: manualPage.current,
      size: manualPage.size,
      examType: manualExamType.value,
      difficultyLevel: manualDifficulty.value,
      keyword: manualKeyword.value || undefined
    }
    if (manualCategories.value.length > 0) params.categories = manualCategories.value
    if (manualSelectedKnowledge.value.length > 0) params.knowledgeTag = manualSelectedKnowledge.value.join(',')
    const res = await getComposeQuestionPage(params)
    if (res.code === 200 && res.data) {
      manualQuestionList.value = res.data.page.records || []
      manualTotalCount.value = res.data.totalCount || res.data.page.total || 0
      manualPage.total = res.data.page.total || 0
      manualPage.pages = res.data.page.pages || Math.ceil(manualPage.total / manualPage.size)
    }
  } catch (e) {
    console.error('加载题目列表失败', e)
    manualQuestionList.value = []
    manualTotalCount.value = 0
    manualPage.total = 0
    manualPage.pages = 0
  }
}

const manualVisiblePages = computed(() => {
  const pages: (number | string)[] = []
  const curr = manualPage.current
  const total = manualPage.pages || 1
  if (total <= 7) { for (let i = 1; i <= total; i++) pages.push(i) }
  else {
    if (curr <= 4) {
      for (let i = 1; i <= 5; i++) pages.push(i)
      pages.push('...'); pages.push(total)
    } else if (curr >= total - 3) {
      pages.push(1); pages.push('...')
      for (let i = total - 4; i <= total; i++) pages.push(i)
    } else {
      pages.push(1); pages.push('...')
      for (let i = curr - 1; i <= curr + 1; i++) pages.push(i)
      pages.push('...'); pages.push(total)
    }
  }
  return pages
})

function isManualSelected(id: number) { return manualSelectedQuestionIds.value.includes(id) }
function addToManualPaper(q: Question) { if (!isManualSelected(q.id)) manualSelectedQuestionIds.value.push(q.id) }
function removeFromManualPaper(id: number) {
  const idx = manualSelectedQuestionIds.value.indexOf(id)
  if (idx >= 0) manualSelectedQuestionIds.value.splice(idx, 1)
}
function batchAddAll() {
  let added = 0
  manualQuestionList.value.forEach(q => {
    if (!isManualSelected(q.id)) { manualSelectedQuestionIds.value.push(q.id); added++ }
  })
  if (added > 0) toast(`已批量加入 ${added} 道题目`)
  else toast('当前页题目均已加入试卷')
}
function clearManualSelection() {
  if (manualSelectedQuestionIds.value.length === 0) return
  if (confirm('确定清空已选题目吗？')) {
    manualSelectedQuestionIds.value = []
    toast('已清空已选题目')
  }
}
async function confirmGenerateManualPaper() {
  if (manualSelectedQuestionIds.value.length === 0) { toast('请先选择题目'); return }
  generatingManual.value = true
  try {
    const title = manualPaperTitle.value.trim() || `手动组卷 - ${new Date().toLocaleDateString()}`
    const res = await composeManualPaper({
      title, examType: manualExamType.value, questionIds: manualSelectedQuestionIds.value
    })
    if (res.code === 200 && res.data) {
      toast(`试卷「${res.data.paperName}」生成成功，共 ${res.data.questionCount} 题，总分 ${res.data.totalScore} 分`)
      manualSelectedQuestionIds.value = []
      manualPaperTitle.value = ''
    } else {
      toast(res.message || '生成试卷失败')
    }
  } catch (e) {
    console.error('生成试卷失败', e)
    toast('生成试卷失败，请稍后重试')
  } finally { generatingManual.value = false }
}

function parseOptions(optStr: string | undefined | null): string[] {
  if (!optStr) return []
  try {
    const parsed = JSON.parse(optStr)
    if (Array.isArray(parsed)) return parsed
  } catch {}
  if (optStr.includes('|')) return optStr.split('|').map(s => s.trim()).filter(Boolean)
  return optStr.split(/[,\n]/).map(s => s.trim()).filter(Boolean)
}

// ========== lifecycle ==========
onMounted(() => {
  timerInterval = setInterval(() => { if (timer.value > 0) timer.value-- }, 1000)
  loadMyUploaded()
})
onUnmounted(() => { if (timerInterval) clearInterval(timerInterval) })
</script>

<style scoped>
.tab-active {
  background: #2563EB;
  color: white;
  box-shadow: 0 4px 6px -1px rgba(37, 99, 235, 0.2);
}
.card-hover {
  transition: all .3s ease;
}
.card-hover:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.08);
}
.btn-primary {
  background: linear-gradient(135deg, #2563EB 0%, #3B82F6 100%);
  color: white;
  box-shadow: 0 4px 6px -1px rgba(37, 99, 235, 0.2);
  transition: all .2s ease;
}
.btn-primary:hover {
  box-shadow: 0 10px 15px -3px rgba(37, 99, 235, 0.25);
}
.paper-card {
  transition: transform .25s ease, box-shadow .25s ease;
}
.paper-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(37, 99, 235, 0.12);
}
</style>

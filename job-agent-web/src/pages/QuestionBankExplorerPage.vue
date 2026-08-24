<script setup>
import { computed, onMounted, ref } from 'vue'
import FolderTreeNode from '../components/FolderTreeNode.vue'
import { createFolder, createQuestion, deleteQuestion, getFolderQuestions, getFolderTree, importQuestionText, renameFolder } from '../api/questionBank'

const folderTree = ref([])
const treeLoading = ref(false)
const treeError = ref('')
const selectedFolderId = ref(null)
const expandedIds = ref([])
const questions = ref([])
const questionsLoading = ref(false)
const questionsError = ref('')
const folderCreateOpen = ref(false)
const folderName = ref('')
const folderCreating = ref(false)
const folderCreateError = ref('')
const renamingId = ref(null)
const renameName = ref('')
const renameLoading = ref(false)
const renameError = ref('')
const addPanelOpen = ref(false)
const importPanelOpen = ref(false)
const questionForm = ref({ question: '', difficulty: '中等', knowledgePoint: '' })
const questionCreating = ref(false)
const questionFormError = ref('')
const deletingIds = ref([])
const itemErrors = ref({})
const importSourceText = ref('')
const importLoading = ref(false)
const importError = ref('')
const importDrafts = ref([])
const importSaving = ref(false)
const importSaveError = ref('')
let treeRequestId = 0
let questionRequestId = 0
let importGeneration = 0
let importRequestId = 0
let draftSequence = 0

const childrenOf = (folder) => Array.isArray(folder?.children) ? folder.children : []
function findFolder(folders, id) {
  for (const folder of folders) {
    if (folder.id === id) return folder
    const found = findFolder(childrenOf(folder), id)
    if (found) return found
  }
  return null
}
function findPath(folders, id, parents = []) {
  for (const folder of folders) {
    const path = [...parents, folder]
    if (folder.id === id) return path
    const found = findPath(childrenOf(folder), id, path)
    if (found.length) return found
  }
  return []
}

const selectedFolder = computed(() => selectedFolderId.value == null ? null : findFolder(folderTree.value, selectedFolderId.value))
const breadcrumbs = computed(() => selectedFolderId.value == null ? [] : findPath(folderTree.value, selectedFolderId.value))
const visibleFolders = computed(() => selectedFolder.value ? childrenOf(selectedFolder.value) : folderTree.value)
const selectedDraftCount = computed(() => importDrafts.value.filter((draft) => draft.selected).length)
const duplicateMessage = (error, fallback) => error?.status === 409 ? fallback : (error?.message || '操作失败，请稍后重试。')

function resetImport() {
  importGeneration += 1
  importRequestId += 1
  importSourceText.value = ''
  importLoading.value = false
  importError.value = ''
  importDrafts.value = []
  importSaving.value = false
  importSaveError.value = ''
}
function cancelRename() {
  renamingId.value = null
  renameName.value = ''
  renameError.value = ''
}
function resetFolderDialogs() {
  folderCreateOpen.value = false
  folderName.value = ''
  folderCreateError.value = ''
  cancelRename()
}
function resetDirectoryContent() {
  questionRequestId += 1
  questions.value = []
  questionsLoading.value = false
  questionsError.value = ''
  questionForm.value = { question: '', difficulty: '中等', knowledgePoint: '' }
  questionFormError.value = ''
  deletingIds.value = []
  itemErrors.value = {}
  addPanelOpen.value = false
  importPanelOpen.value = false
  resetImport()
}

async function loadFolderTree() {
  const requestId = ++treeRequestId
  treeLoading.value = true
  treeError.value = ''
  try {
    const response = await getFolderTree()
    if (requestId !== treeRequestId) return
    folderTree.value = Array.isArray(response) ? response : []
    if (selectedFolderId.value != null && !findFolder(folderTree.value, selectedFolderId.value)) {
      selectedFolderId.value = null
      resetDirectoryContent()
    }
    const validExpanded = expandedIds.value.filter((id) => findFolder(folderTree.value, id))
    const ancestors = findPath(folderTree.value, selectedFolderId.value).slice(0, -1).map((folder) => folder.id)
    expandedIds.value = [...new Set([...validExpanded, ...ancestors])]
  } catch (error) {
    if (requestId === treeRequestId) treeError.value = error.message || '目录加载失败，请稍后重试。'
  } finally {
    if (requestId === treeRequestId) treeLoading.value = false
  }
}

async function loadQuestions(folderId = selectedFolderId.value) {
  if (folderId == null) return
  const requestId = ++questionRequestId
  questionsLoading.value = true
  questionsError.value = ''
  try {
    const response = await getFolderQuestions(folderId)
    if (requestId === questionRequestId && selectedFolderId.value === folderId) {
      questions.value = Array.isArray(response) ? response : []
      const ids = new Set(questions.value.map((item) => item.id))
      deletingIds.value = deletingIds.value.filter((id) => ids.has(id))
      itemErrors.value = Object.fromEntries(Object.entries(itemErrors.value).filter(([id]) => ids.has(Number(id))))
    }
  } catch (error) {
    if (requestId === questionRequestId && selectedFolderId.value === folderId) questionsError.value = error.message || '题目加载失败，请稍后重试。'
  } finally {
    if (requestId === questionRequestId && selectedFolderId.value === folderId) questionsLoading.value = false
  }
}

function openRoot() {
  if (selectedFolderId.value == null) return
  selectedFolderId.value = null
  resetFolderDialogs()
  resetDirectoryContent()
}
function openFolder(folder) {
  if (!folder || selectedFolderId.value === folder.id) return
  selectedFolderId.value = folder.id
  expandedIds.value = [...new Set([...expandedIds.value, ...findPath(folderTree.value, folder.id).slice(0, -1).map((item) => item.id)])]
  resetFolderDialogs()
  resetDirectoryContent()
  loadQuestions(folder.id)
}
function toggleFolder(id) {
  expandedIds.value = expandedIds.value.includes(id) ? expandedIds.value.filter((itemId) => itemId !== id) : [...expandedIds.value, id]
}
function openCreateFolder() {
  cancelRename()
  folderName.value = ''
  folderCreateError.value = ''
  folderCreateOpen.value = true
}
async function submitFolder() {
  const name = folderName.value.trim()
  folderCreateError.value = ''
  if (!name) return void (folderCreateError.value = '请输入目录名称')
  const parentId = selectedFolderId.value
  folderCreating.value = true
  try {
    const created = await createFolder({ name, parentId })
    folderCreateOpen.value = false
    folderName.value = ''
    if (parentId != null) expandedIds.value = [...new Set([...expandedIds.value, parentId])]
    await loadFolderTree()
    const folder = findFolder(folderTree.value, created.id)
    if (folder) openFolder(folder)
  } catch (error) {
    folderCreateError.value = duplicateMessage(error, '该目录名称已存在')
  } finally {
    folderCreating.value = false
  }
}
function startRename(folder = selectedFolder.value) {
  if (!folder) return
  folderCreateOpen.value = false
  renamingId.value = folder.id
  renameName.value = folder.name || ''
  renameError.value = ''
}
async function submitRename() {
  const name = renameName.value.trim()
  renameError.value = ''
  if (!name) return void (renameError.value = '请输入目录名称')
  renameLoading.value = true
  try {
    await renameFolder(renamingId.value, name)
    cancelRename()
    await loadFolderTree()
  } catch (error) {
    renameError.value = duplicateMessage(error, '该目录名称已存在')
  } finally {
    renameLoading.value = false
  }
}
function toggleAddPanel() {
  addPanelOpen.value = !addPanelOpen.value
  if (addPanelOpen.value) importPanelOpen.value = false
}
function toggleImportPanel() {
  importPanelOpen.value = !importPanelOpen.value
  if (importPanelOpen.value) addPanelOpen.value = false
}

async function submitQuestion() {
  const question = questionForm.value.question.trim()
  questionFormError.value = ''
  if (!question) return void (questionFormError.value = '请输入题目内容')
  const folderId = selectedFolderId.value
  if (folderId == null) return
  questionCreating.value = true
  try {
    await createQuestion({ folderId, question, difficulty: questionForm.value.difficulty, knowledgePoint: questionForm.value.knowledgePoint.trim() })
    questionForm.value = { question: '', difficulty: '中等', knowledgePoint: '' }
    await loadQuestions(folderId)
  } catch (error) {
    questionFormError.value = duplicateMessage(error, '该题已存在于当前目录')
  } finally {
    questionCreating.value = false
  }
}

async function organizeImportText() {
  const text = importSourceText.value.trim()
  importError.value = ''
  importSaveError.value = ''
  if (!text) return void (importError.value = '请输入需要整理的题目文字')
  if (importSourceText.value.length > 20000) return void (importError.value = '题目文字不能超过20000字符')
  const folderId = selectedFolderId.value
  if (folderId == null) return
  const generation = importGeneration
  const requestId = ++importRequestId
  importLoading.value = true
  importDrafts.value = []
  try {
    const response = await importQuestionText(text)
    if (generation !== importGeneration || requestId !== importRequestId || selectedFolderId.value !== folderId) return
    importDrafts.value = (Array.isArray(response?.questions) ? response.questions : []).map((draft) => ({ key: ++draftSequence, selected: true, question: draft?.question || '', difficulty: draft?.difficulty || '中等', knowledgePoint: draft?.knowledgePoint || '', questionError: '', status: 'idle', saveError: '' }))
    if (!importDrafts.value.length) importError.value = '未识别到有效题目'
  } catch (error) {
    if (generation === importGeneration && requestId === importRequestId && selectedFolderId.value === folderId) importError.value = error.message || '题目整理失败，请稍后重试。'
  } finally {
    if (generation === importGeneration && requestId === importRequestId) importLoading.value = false
  }
}
function selectAllDrafts(selected) {
  importDrafts.value.forEach((draft) => { draft.selected = selected })
  importSaveError.value = ''
}
function clearDraftResult(draft) {
  draft.questionError = ''
  if (draft.status === 'error' || draft.status === 'exists') {
    draft.status = 'idle'
    draft.saveError = ''
  }
}
async function saveSelectedDrafts() {
  const folderId = selectedFolderId.value
  if (importSaving.value || folderId == null) return
  importSaveError.value = ''
  const selected = importDrafts.value.filter((draft) => draft.selected)
  if (!selected.length) return void (importSaveError.value = '请选择需要保存的题目')
  const pending = selected.filter((draft) => !['saved', 'exists'].includes(draft.status))
  pending.forEach((draft) => { draft.questionError = draft.question.trim() ? '' : '请输入题目内容' })
  const valid = pending.filter((draft) => !draft.questionError)
  if (!valid.length) return void (importSaveError.value = pending.some((draft) => draft.questionError) ? '请完善选中题目的内容' : '所选题目已经处理完成')
  const generation = importGeneration
  let savedCount = 0
  importSaving.value = true
  for (const draft of valid) {
    if (generation !== importGeneration || selectedFolderId.value !== folderId) break
    draft.status = 'saving'
    draft.saveError = ''
    try {
      await createQuestion({ folderId, question: draft.question.trim(), difficulty: draft.difficulty, knowledgePoint: draft.knowledgePoint.trim() })
      if (generation !== importGeneration || selectedFolderId.value !== folderId) break
      draft.status = 'saved'
      savedCount += 1
    } catch (error) {
      if (generation !== importGeneration || selectedFolderId.value !== folderId) break
      if (error.status === 409) draft.status = 'exists'
      else {
        draft.status = 'error'
        draft.saveError = error.message || '保存失败，请稍后重试。'
      }
    }
  }
  if (generation === importGeneration && selectedFolderId.value === folderId) {
    importSaving.value = false
    if (savedCount) await loadQuestions(folderId)
  }
}

async function removeQuestion(id) {
  if (!window.confirm('确定从个人题库中移除这道题吗？')) return
  deletingIds.value = [...deletingIds.value, id]
  itemErrors.value = { ...itemErrors.value, [id]: '' }
  try {
    await deleteQuestion(id)
    questions.value = questions.value.filter((item) => item.id !== id)
    const errors = { ...itemErrors.value }
    delete errors[id]
    itemErrors.value = errors
  } catch (error) {
    itemErrors.value = { ...itemErrors.value, [id]: error.message || '移除题目失败，请稍后重试。' }
  } finally {
    deletingIds.value = deletingIds.value.filter((itemId) => itemId !== id)
  }
}
function formatTime(value) {
  if (!value) return '时间未知'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}
onMounted(loadFolderTree)
</script>

<template>
  <section class="question-bank-page question-bank-explorer-page">
    <header class="question-bank-heading"><div><h2>个人题库</h2><p>像管理文件一样整理目录与题目，目录支持任意层级。</p></div><button class="secondary-button" type="button" :disabled="treeLoading" @click="loadFolderTree">{{ treeLoading ? '刷新中...' : '刷新' }}</button></header>
    <div v-if="treeError" class="question-bank-page-error"><p>{{ treeError }}</p><button class="secondary-button" type="button" @click="loadFolderTree">重新加载</button></div>
    <div class="question-bank-explorer">
      <aside class="explorer-navigation">
        <header><span>目录</span><button type="button" title="新建根目录" @click="openRoot(); openCreateFolder()">＋</button></header>
        <button class="explorer-home-row" :class="{ active: selectedFolderId == null }" type="button" @click="openRoot"><span class="explorer-home-icon">⌂</span><span>个人题库</span></button>
        <div v-if="treeLoading && !folderTree.length" class="folder-column-state"><span class="spinner"></span>正在加载目录...</div>
        <div v-else-if="folderTree.length" class="explorer-tree"><FolderTreeNode v-for="folder in folderTree" :key="folder.id" :node="folder" :selected-id="selectedFolderId" :expanded-ids="expandedIds" @select="openFolder" @toggle="toggleFolder" @rename="startRename" /></div>
        <p v-else-if="!treeLoading" class="explorer-tree-empty">还没有目录</p>
      </aside>
      <main class="explorer-content">
        <div class="explorer-command-bar">
          <button class="explorer-command primary" type="button" @click="openCreateFolder"><span>＋</span>新建文件夹</button>
          <button class="explorer-command" type="button" :disabled="!selectedFolder" @click="startRename()">重命名</button><span class="explorer-command-separator"></span>
          <button class="explorer-command" type="button" :disabled="!selectedFolder" @click="toggleAddPanel">添加题目</button>
          <button class="explorer-command" type="button" :disabled="!selectedFolder" @click="toggleImportPanel">AI整理导入</button>
        </div>
        <nav class="explorer-breadcrumb" aria-label="当前目录"><button type="button" @click="openRoot">个人题库</button><template v-for="folder in breadcrumbs" :key="folder.id"><span>›</span><button type="button" @click="openFolder(folder)">{{ folder.name }}</button></template></nav>

        <form v-if="folderCreateOpen" class="explorer-inline-dialog" @submit.prevent="submitFolder"><div><strong>新建文件夹</strong><small>位置：{{ selectedFolder?.name || '个人题库' }}</small></div><input v-model="folderName" type="text" maxlength="100" placeholder="输入文件夹名称" :disabled="folderCreating"><button type="button" :disabled="folderCreating" @click="folderCreateOpen = false; folderCreateError = ''">取消</button><button class="confirm" type="submit" :disabled="folderCreating">{{ folderCreating ? '创建中...' : '创建' }}</button><p v-if="folderCreateError">{{ folderCreateError }}</p></form>
        <form v-if="renamingId != null" class="explorer-inline-dialog" @submit.prevent="submitRename"><div><strong>重命名文件夹</strong></div><input v-model="renameName" type="text" maxlength="100" :disabled="renameLoading"><button type="button" :disabled="renameLoading" @click="cancelRename">取消</button><button class="confirm" type="submit" :disabled="renameLoading">{{ renameLoading ? '保存中...' : '保存' }}</button><p v-if="renameError">{{ renameError }}</p></form>

        <section class="explorer-directory-view">
          <header class="explorer-section-heading"><h3>{{ selectedFolder?.name || '个人题库' }}</h3><span>{{ visibleFolders.length }} 个文件夹<span v-if="selectedFolder">，{{ questions.length }} 道题目</span></span></header>
          <div v-if="visibleFolders.length" class="explorer-folder-grid"><button v-for="folder in visibleFolders" :key="folder.id" type="button" @click="openFolder(folder)"><span class="explorer-folder-icon large"></span><span><strong :title="folder.name">{{ folder.name }}</strong><small>{{ childrenOf(folder).length }} 个子文件夹</small></span><span class="explorer-folder-arrow">›</span></button></div>
          <p v-else class="explorer-folder-empty">当前目录没有子文件夹。</p>

          <template v-if="selectedFolder">
            <section v-if="addPanelOpen" class="explorer-tool-panel"><header><div><h4>添加文字题目</h4><p>题目将保存到“{{ selectedFolder.name }}”。</p></div><button type="button" @click="addPanelOpen = false">关闭</button></header><form class="personal-question-form" @submit.prevent="submitQuestion"><label><span>题目内容</span><textarea v-model="questionForm.question" maxlength="10000" placeholder="输入需要整理的题目" :disabled="questionCreating"></textarea></label><div class="personal-question-form-row"><label><span>难度</span><select v-model="questionForm.difficulty" :disabled="questionCreating"><option>基础</option><option>中等</option><option>困难</option></select></label><label><span>知识点（可选）</span><input v-model="questionForm.knowledgePoint" type="text" maxlength="200" placeholder="例如：Redis缓存" :disabled="questionCreating"></label></div><div class="personal-question-form-actions"><p v-if="questionFormError">{{ questionFormError }}</p><button class="primary-button" type="submit" :disabled="questionCreating">{{ questionCreating ? '添加中...' : '添加到当前目录' }}</button></div></form></section>

            <section v-if="importPanelOpen" class="question-import-section explorer-tool-panel"><header class="question-import-heading explorer-tool-heading"><div><h4>AI整理导入</h4><p>整理后由你确认再保存到“{{ selectedFolder.name }}”。</p></div><button type="button" @click="importPanelOpen = false">关闭</button></header><div class="question-import-source" :class="{ invalid: importError && !importDrafts.length }"><textarea v-model="importSourceText" maxlength="20000" placeholder="粘贴需要整理的题目文字" :disabled="importLoading || importSaving" @input="importError = ''"></textarea><span>{{ importSourceText.length }}/20000</span></div><div class="question-import-actions"><p v-if="importError">{{ importError }}</p><button class="secondary-button question-import-button" type="button" :disabled="importLoading || importSaving" @click="organizeImportText">{{ importLoading ? '整理中...' : 'AI整理题目' }}</button></div>
              <div v-if="importDrafts.length" class="question-import-preview"><div class="question-import-preview-toolbar"><div><h5>整理结果预览</h5><span>已选择 {{ selectedDraftCount }} / {{ importDrafts.length }}</span></div><div><button type="button" :disabled="importSaving" @click="selectAllDrafts(true)">全选</button><button type="button" :disabled="importSaving" @click="selectAllDrafts(false)">取消全选</button></div></div><div class="question-import-draft-list"><article v-for="(draft, index) in importDrafts" :key="draft.key" class="question-import-draft" :class="{ selected: draft.selected }"><header><label><input v-model="draft.selected" type="checkbox" :disabled="importSaving"><span>题目 {{ index + 1 }}</span></label><span v-if="draft.status === 'saved'" class="draft-save-status saved">已保存</span><span v-else-if="draft.status === 'exists'" class="draft-save-status exists">当前目录已存在</span><span v-else-if="draft.status === 'saving'" class="draft-save-status saving">保存中...</span><span v-else-if="draft.status === 'error'" class="draft-save-status failed">保存失败</span></header><label class="question-import-draft-question"><span>题目内容</span><textarea v-model="draft.question" maxlength="10000" :disabled="importSaving || draft.status === 'saved'" @input="clearDraftResult(draft)"></textarea></label><p v-if="draft.questionError" class="question-import-draft-error">{{ draft.questionError }}</p><div class="question-import-draft-fields"><label><span>难度</span><select v-model="draft.difficulty" :disabled="importSaving || draft.status === 'saved'" @change="clearDraftResult(draft)"><option>基础</option><option>中等</option><option>困难</option></select></label><label><span>知识点</span><input v-model="draft.knowledgePoint" type="text" maxlength="200" :disabled="importSaving || draft.status === 'saved'" @input="clearDraftResult(draft)"></label></div><p v-if="draft.saveError" class="question-import-draft-error">{{ draft.saveError }}</p></article></div><footer class="question-import-save-actions"><p v-if="importSaveError">{{ importSaveError }}</p><button class="primary-button" type="button" :disabled="importSaving || importLoading" @click="saveSelectedDrafts">{{ importSaving ? '保存中...' : '保存选中题目' }}</button></footer></div>
            </section>

            <section class="explorer-question-section"><header class="explorer-section-heading"><h3>当前目录题目</h3><span>{{ questions.length }} 道</span></header><div v-if="questionsLoading" class="personal-question-loading"><span class="spinner"></span>正在加载题目...</div><div v-else-if="questionsError" class="question-bank-page-error compact"><p>{{ questionsError }}</p><button class="secondary-button" type="button" @click="loadQuestions()">重新加载</button></div><div v-else-if="questions.length" class="personal-question-list"><article v-for="(item, index) in questions" :key="item.id" class="personal-question-card"><header><span class="personal-question-number">{{ index + 1 }}</span><div><div class="personal-question-meta"><span :class="['difficulty-label', { 'difficulty-basic': item.difficulty === '基础', 'difficulty-medium': item.difficulty === '中等', 'difficulty-hard': item.difficulty === '困难', 'difficulty-default': !['基础', '中等', '困难'].includes(item.difficulty) }]">{{ item.difficulty || '未标注' }}</span><span>知识点：{{ item.knowledgePoint || '未分类' }}</span></div><h4>{{ item.question }}</h4></div></header><footer><div><time :datetime="item.createdAt">添加于 {{ formatTime(item.createdAt) }}</time><p v-if="itemErrors[item.id]">{{ itemErrors[item.id] }}</p></div><button type="button" :disabled="deletingIds.includes(item.id)" @click="removeQuestion(item.id)">{{ deletingIds.includes(item.id) ? '移除中...' : '移除题目' }}</button></footer></article></div><div v-else class="personal-question-empty"><h4>当前目录暂无题目</h4><p>可使用上方“添加题目”或“AI整理导入”。</p></div></section>
          </template>
          <div v-else class="explorer-root-hint"><p>选择一个文件夹后，可以查看该目录中的题目并继续创建子目录。</p></div>
        </section>
      </main>
    </div>
  </section>
</template>

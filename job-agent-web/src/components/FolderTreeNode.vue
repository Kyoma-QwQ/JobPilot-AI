<script setup>
defineOptions({ name: 'FolderTreeNode' })

const props = defineProps({
  node: { type: Object, required: true },
  selectedId: { type: [Number, String], default: null },
  expandedIds: { type: Array, default: () => [] },
  level: { type: Number, default: 0 },
})

const emit = defineEmits(['select', 'toggle', 'rename'])

function childrenOf(node) {
  return Array.isArray(node?.children) ? node.children : []
}
</script>

<template>
  <div class="explorer-tree-node">
    <div
      class="explorer-tree-row"
      :class="{ active: selectedId === node.id }"
      :style="{ '--tree-level': level }"
    >
      <button
        v-if="childrenOf(node).length"
        class="explorer-tree-toggle"
        type="button"
        :aria-label="expandedIds.includes(node.id) ? '收起目录' : '展开目录'"
        @click.stop="emit('toggle', node.id)"
      >{{ expandedIds.includes(node.id) ? '⌄' : '›' }}</button>
      <span v-else class="explorer-tree-toggle placeholder"></span>
      <button class="explorer-tree-select" type="button" @click="emit('select', node)">
        <span class="explorer-folder-icon" aria-hidden="true"></span>
        <span :title="node.name">{{ node.name }}</span>
      </button>
      <button class="explorer-tree-rename" type="button" title="重命名" @click.stop="emit('rename', node)">···</button>
    </div>

    <div v-if="childrenOf(node).length && expandedIds.includes(node.id)" class="explorer-tree-children">
      <FolderTreeNode
        v-for="child in childrenOf(node)"
        :key="child.id"
        :node="child"
        :selected-id="selectedId"
        :expanded-ids="expandedIds"
        :level="level + 1"
        @select="emit('select', $event)"
        @toggle="emit('toggle', $event)"
        @rename="emit('rename', $event)"
      />
    </div>
  </div>
</template>

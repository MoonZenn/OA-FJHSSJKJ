<template>
  <div class="reply-item" :style="indentStyle">
    <div class="reply-avatar">{{ reply.userName.charAt(0) }}</div>
    <div class="reply-body">
      <div class="reply-header">
        <span class="reply-user">{{ reply.userName }}</span>
        <span class="reply-to" v-if="parentUserName">回复 {{ parentUserName }}</span>
        <span class="reply-time">{{ formatTime(reply.createTime) }}</span>
        <a v-if="canDeleteMsg(reply)" class="text-danger reply-delete" @click="$emit('delete', reply)">删除</a>
      </div>
      <div class="reply-text">{{ reply.content }}</div>
      <div class="reply-files" v-if="reply.files && reply.files.length">
        <span class="file-item-sm" v-for="f in reply.files" :key="f.id">
          📎 <a class="file-download" @click="$emit('download', f)">{{ f.fileName }}</a>
        </span>
      </div>
      <div class="reply-actions" v-if="depth < 1">
        <a class="text-primary" @click="$emit('reply', reply.id)">回复</a>
      </div>
      <template v-if="depth < 1">
        <ReplyItem
          v-for="child in children"
          :key="child.id"
          :reply="child"
          :all-replies="allReplies"
          :depth="depth + 1"
          :can-delete-msg="canDeleteMsg"
          :format-time="formatTime"
          @reply="$emit('reply', $event)"
          @delete="$emit('delete', $event)"
          @download="$emit('download', $event)"
        />
      </template>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ReplyItem',
  props: {
    reply: Object,
    allReplies: Array,
    depth: Number,
    canDeleteMsg: Function,
    formatTime: Function
  },
  computed: {
    children() {
      return this.allReplies.filter(r => r.parentId == this.reply.id)
    },
    indentStyle() {
      return { marginLeft: Math.min(this.depth * 24, 96) + 'px' }
    },
    parentUserName() {
      if (!this.reply.parentId) return null
      const parent = this.allReplies.find(r => r.id == this.reply.parentId)
      return parent ? parent.userName : null
    }
  }
}
</script>

<style scoped>
.reply-item { display: flex; gap: 10px; padding: 10px 0; border-bottom: 1px solid #f5f5f5; }
.reply-item:last-child { border-bottom: none; }
.reply-avatar { width: 28px; height: 28px; border-radius: 50%; background: var(--primary); color: #fff; font-size: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.reply-body { flex: 1; }
.reply-header { margin-bottom: 4px; display: flex; align-items: center; gap: 8px; }
.reply-user { font-size: 12px; font-weight: 600; color: var(--text-color); }
.reply-to { font-size: 11px; color: #aaa; }
.reply-time { font-size: 11px; color: var(--text-muted); }
.reply-delete { font-size: 11px; cursor: pointer; margin-left: auto; }
.reply-text { font-size: 13px; line-height: 1.6; color: #555; white-space: pre-wrap; margin-bottom: 4px; }
.reply-files { margin-bottom: 4px; }
.file-item-sm { font-size: 12px; color: var(--primary); margin-right: 12px; }
.file-item-sm a { font-size: 11px; cursor: pointer; }
.reply-actions { margin-top: 2px; }
.reply-actions a { font-size: 11px; cursor: pointer; }
.text-primary { color: var(--primary); cursor: pointer; }
.text-danger { color: #ff5722; cursor: pointer; }
.text-muted { color: var(--text-muted); }
</style>
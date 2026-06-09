import { useState } from "react";
import type { Tag } from "../domain/types";

export interface TagSelectorProps {
  tags: Tag[];
  selectedIds: string[];
  onChange: (tagIds: string[]) => void;
  onCreateTag?: (name: string) => void;
  isCreating?: boolean;
}

export function TagSelector({
  tags,
  selectedIds,
  onChange,
  onCreateTag,
  isCreating = false,
}: TagSelectorProps) {
  const [newTagName, setNewTagName] = useState("");

  function toggleTag(tagId: string) {
    const next = selectedIds.includes(tagId)
      ? selectedIds.filter((id) => id !== tagId)
      : [...selectedIds, tagId];
    onChange(next);
  }

  function handleCreate(e: React.FormEvent) {
    e.preventDefault();
    const name = newTagName.trim();
    if (!name || !onCreateTag) return;
    onCreateTag(name);
    setNewTagName("");
  }

  return (
    <div className="tag-selector">
      <span className="tag-selector-label">Etiquetas</span>
      <div className="tag-selector-list">
        {tags.map((tag) => (
          <label key={tag.id} className="tag-chip">
            <input
              type="checkbox"
              checked={selectedIds.includes(tag.id)}
              onChange={() => toggleTag(tag.id)}
            />
            {tag.name}
          </label>
        ))}
        {tags.length === 0 && <span className="tag-selector-empty">Nenhuma etiqueta cadastrada.</span>}
      </div>
      {onCreateTag && (
        <form className="tag-selector-create" onSubmit={handleCreate}>
          <input
            type="text"
            placeholder="Nova etiqueta"
            maxLength={50}
            value={newTagName}
            onChange={(e) => setNewTagName(e.target.value)}
            aria-label="Nome da nova etiqueta"
          />
          <button type="submit" disabled={isCreating || !newTagName.trim()}>
            {isCreating ? "Criando…" : "Adicionar"}
          </button>
        </form>
      )}
    </div>
  );
}

import { useMemo } from 'react';

interface JsonEditorProps {
  label: string;
  value: string;
  onChange: (value: string) => void;
  error?: string | null;
}

function escapeHtml(text: string) {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;');
}

function highlightJson(input: string) {
  const escaped = escapeHtml(input);
  return escaped
    .replace(/"(\\u[a-fA-F0-9]{4}|\\[^u]|[^\\"])*"(?=\s*:)/g, '<span class="json-key">$&</span>')
    .replace(/"(\\u[a-fA-F0-9]{4}|\\[^u]|[^\\"])*"/g, '<span class="json-string">$&</span>')
    .replace(/\b(true|false|null)\b/g, '<span class="json-literal">$1</span>')
    .replace(/-?\b\d+(?:\.\d+)?\b/g, '<span class="json-number">$&</span>');
}

export function JsonEditor({ label, value, onChange, error }: JsonEditorProps) {
  const highlighted = useMemo(() => highlightJson(value), [value]);

  return (
    <div>
      <div className="flex items-center justify-between">
        <label className="text-xs font-semibold uppercase tracking-wide text-slate-400">{label}</label>
        <button
          type="button"
          className="text-xs font-semibold uppercase tracking-wide text-slate-500 hover:text-slate-700"
          onClick={() => {
            try {
              const formatted = JSON.stringify(JSON.parse(value), null, 2);
              onChange(formatted);
            } catch {
              // Keep as-is if invalid JSON.
            }
          }}
        >
          Format JSON
        </button>
      </div>
      <div className="relative mt-2">
        <pre
          aria-hidden
          className="json-editor-highlight"
          dangerouslySetInnerHTML={{ __html: highlighted + '\n' }}
        />
        <textarea
          value={value}
          onChange={(event) => onChange(event.target.value)}
          className={`json-editor-input ${error ? 'json-editor-error' : ''}`}
          rows={8}
        />
      </div>
      {error && <p className="mt-2 text-xs font-semibold text-rose-600">{error}</p>}
    </div>
  );
}

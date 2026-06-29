import { useEffect, useMemo, useState } from "react";
import "./App.css";

const API_BASE_URL = "http://localhost:8080/api/snippets";

const examples = {
  PYTHON: `def add(a, b):
    return a + b`,
  JAVASCRIPT: `function add(a, b) {
  return a + b;
}`,
};

function App() {
  const [language, setLanguage] = useState("PYTHON");
  const [code, setCode] = useState(examples.PYTHON);
  const [result, setResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);
  const [historyLoading, setHistoryLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    loadHistory();
  }, []);

  const hasOptimizedDiff = useMemo(() => {
    if (!result) return false;
    return normalize(result.originalCode) !== normalize(result.optimizedCode);
  }, [result]);

  async function loadHistory() {
    try {
      setHistoryLoading(true);
      const response = await fetch(API_BASE_URL);

      if (!response.ok) {
        throw new Error("Unable to fetch snippet history.");
      }

      const data = await response.json();
      setHistory(data);
    } catch (err) {
      console.error(err);
    } finally {
      setHistoryLoading(false);
    }
  }

  async function analyzeCode() {
    if (!code.trim()) {
      setError("Please enter a code snippet before analyzing.");
      return;
    }

    try {
      setLoading(true);
      setError("");
      setResult(null);

      const response = await fetch(`${API_BASE_URL}/analyze`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          language,
          code,
        }),
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message || "Something went wrong while analyzing code.");
      }

      setResult(data);
      await loadHistory();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function handleLanguageChange(value) {
    setLanguage(value);
    setCode(examples[value]);
    setResult(null);
    setError("");
  }

  function openHistoryItem(item) {
    setLanguage(item.language);
    setCode(item.originalCode);
    setResult(item);
    setError("");
  }

  function normalize(value) {
    return (value || "").trim().replace(/\r\n/g, "\n");
  }

  return (
    <main className="app-shell">
      <section className="hero">
        <div>
          <p className="eyebrow">AI Code Analysis Tool</p>
          <h1>AI-Powered Code Explainer</h1>
          <p className="hero-text">
            Paste a Python or JavaScript snippet and get a plain-English explanation,
            key code parts, complexity analysis, and an optimized version.
          </p>
        </div>

        <div className="status-pill">
          <span className="status-dot"></span>
          Spring Boot + React + Gemini
        </div>
      </section>

      <section className="layout">
        <div className="left-column">
          <div className="card">
            <div className="card-header">
              <div>
                <h2>Code Input</h2>
                <p>Select language and submit your snippet for AI analysis.</p>
              </div>

              <select
                value={language}
                onChange={(event) => handleLanguageChange(event.target.value)}
                className="language-select"
              >
                <option value="PYTHON">Python</option>
                <option value="JAVASCRIPT">JavaScript</option>
              </select>
            </div>

            <textarea
              className="code-editor"
              value={code}
              onChange={(event) => setCode(event.target.value)}
              spellCheck="false"
            />

            <div className="actions">
              <button onClick={analyzeCode} disabled={loading}>
                {loading ? "Analyzing..." : "Explain Code"}
              </button>

              <button
                className="secondary-button"
                onClick={() => setCode(examples[language])}
                disabled={loading}
              >
                Reset Example
              </button>
            </div>

            {error && <div className="error-box">{error}</div>}
          </div>

          {result && (
            <>
              <div className="card">
                <h2>Plain-English Explanation</h2>
                <p className="explanation">{result.explanation}</p>
              </div>

              <div className="grid-two">
                <div className="card">
                  <h2>Complexity</h2>
                  <div className="metric-row">
                    <span>Time</span>
                    <strong>{result.timeComplexity || "Not detected"}</strong>
                  </div>
                  <div className="metric-row">
                    <span>Space</span>
                    <strong>{result.spaceComplexity || "Not detected"}</strong>
                  </div>
                </div>

                <div className="card">
                  <h2>Key Parts</h2>
                  {result.keyParts?.length ? (
                    <ul className="key-list">
                      {result.keyParts.map((part, index) => (
                        <li key={`${part}-${index}`}>{part}</li>
                      ))}
                    </ul>
                  ) : (
                    <p className="muted">No key parts detected.</p>
                  )}
                </div>
              </div>

              <div className="card">
                <h2>Highlighted Code</h2>
                <CodeBlock code={result.originalCode} keyParts={result.keyParts} />
              </div>

              <div className="card">
                <h2>Optimized Code</h2>
                <p className="muted">{result.optimizationSummary}</p>
                <CodeBlock code={result.optimizedCode} keyParts={[]} />
              </div>

              <div className="card">
                <h2>Diff View</h2>
                {hasOptimizedDiff ? (
                  <DiffView
                    originalCode={result.originalCode}
                    optimizedCode={result.optimizedCode}
                  />
                ) : (
                  <p className="muted">
                    No meaningful code changes were suggested. The original code is already optimal for this case.
                  </p>
                )}
              </div>
            </>
          )}
        </div>

        <aside className="right-column">
          <div className="card sticky-card">
            <h2>Recent Snippets</h2>
            <p className="muted">Click any previous submission to review it again.</p>

            {historyLoading && <p className="muted">Loading history...</p>}

            {!historyLoading && history.length === 0 && (
              <p className="muted">No snippets analyzed yet.</p>
            )}

            <div className="history-list">
              {history.map((item) => (
                <button
                  key={item.id}
                  className="history-item"
                  onClick={() => openHistoryItem(item)}
                >
                  <span className="history-language">{item.language}</span>
                  <span className="history-preview">
                    {item.originalCode.slice(0, 90)}
                    {item.originalCode.length > 90 ? "..." : ""}
                  </span>
                </button>
              ))}
            </div>
          </div>
        </aside>
      </section>
    </main>
  );
}

function CodeBlock({ code, keyParts }) {
  const lines = (code || "").split("\n");

  function isHighlighted(line) {
    const trimmedLine = line.trim();

    if (!trimmedLine) return false;

    return keyParts?.some((part) => {
      const trimmedPart = String(part).trim();
      return trimmedPart && (trimmedLine.includes(trimmedPart) || trimmedPart.includes(trimmedLine));
    });
  }

  return (
    <pre className="code-block">
      {lines.map((line, index) => (
        <div
          key={`${line}-${index}`}
          className={`code-line ${isHighlighted(line) ? "highlighted-line" : ""}`}
        >
          <span className="line-number">{index + 1}</span>
          <code>{line || " "}</code>
        </div>
      ))}
    </pre>
  );
}

function DiffView({ originalCode, optimizedCode }) {
  const originalLines = (originalCode || "").split("\n");
  const optimizedLines = (optimizedCode || "").split("\n");
  const maxLines = Math.max(originalLines.length, optimizedLines.length);

  const rows = Array.from({ length: maxLines }, (_, index) => {
    const oldLine = originalLines[index] || "";
    const newLine = optimizedLines[index] || "";
    const changed = oldLine !== newLine;

    return {
      lineNumber: index + 1,
      oldLine,
      newLine,
      changed,
    };
  });

  return (
    <div className="diff-view">
      <div className="diff-header">
        <span>Original</span>
        <span>Optimized</span>
      </div>

      {rows.map((row) => (
        <div key={row.lineNumber} className={`diff-row ${row.changed ? "changed" : ""}`}>
          <div>
            <span className="line-number">{row.lineNumber}</span>
            <code>{row.oldLine || " "}</code>
          </div>
          <div>
            <span className="line-number">{row.lineNumber}</span>
            <code>{row.newLine || " "}</code>
          </div>
        </div>
      ))}
    </div>
  );
}

export default App;
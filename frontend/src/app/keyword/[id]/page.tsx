"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import Markdown from "react-markdown";
import { LoadError, Loading } from "@/components/LoadStatus";
import { getKeyword, getQuestions, type Level } from "@/lib/api";
import { createRecordStore } from "@/lib/records";
import { hasAttemptFor } from "@/lib/session";
import { useAsync } from "@/lib/use-async";

const PLAYABLE: { level: Exclude<Level, "ADVANCED">; label: string }[] = [
  { level: "BASIC", label: "초급" },
  { level: "INTERMEDIATE", label: "중급" },
];

async function loadKeywordScreen(id: string) {
  const keyword = await getKeyword(id);
  const store = await createRecordStore();
  const { attempts } = await store.load();
  // A level is "완료" when any attempt exists for one of its questions; ids come from getQuestions.
  const done: Record<string, boolean> = {};
  for (const { level } of PLAYABLE) {
    if (keyword.counts[level] > 0) {
      const qs = await getQuestions(id, level);
      done[level] = hasAttemptFor(
        qs.map((q) => q.id),
        attempts,
      );
    }
  }
  return { keyword, done };
}

export default function KeywordPage() {
  const params = useParams<{ id: string }>();
  const id = params.id;
  const { data, loading, failed, reload } = useAsync(() => loadKeywordScreen(id), id);

  if (failed) return <LoadError onRetry={reload} />;
  if (loading || !data) return <Loading />;
  const { keyword, done } = data;

  return (
    <>
      <p>
        <Link href="/">← 목록</Link>
      </p>
      <h1>{keyword.name}</h1>
      <article className="concept">
        <Markdown>{keyword.conceptMd}</Markdown>
      </article>
      <h2>문제 풀기</h2>
      <ul className="level-list">
        {PLAYABLE.map(({ level, label }) => (
          <li key={level}>
            {keyword.counts[level] > 0 ? (
              <Link
                className="level-btn"
                href={`/quiz?keyword=${encodeURIComponent(keyword.id)}&level=${level}`}
              >
                <span>
                  {label} ({keyword.counts[level]}문제)
                </span>
                {done[level] && <span className="badge">완료</span>}
              </Link>
            ) : (
              <span className="level-btn disabled" aria-disabled="true">
                {label} (문제 없음)
              </span>
            )}
          </li>
        ))}
        <li>
          <button type="button" className="level-btn disabled" disabled>
            <span>고급</span>
            <span className="badge">곧 제공</span>
          </button>
        </li>
      </ul>
    </>
  );
}

"use client";

import Link from "next/link";
import { LoadError, Loading } from "@/components/LoadStatus";
import { getCategories } from "@/lib/api";
import { useAsync } from "@/lib/use-async";

export default function HomePage() {
  const { data, loading, failed, reload } = useAsync(getCategories, "categories");

  return (
    <>
      <h1>학습</h1>
      {failed ? (
        <LoadError onRetry={reload} />
      ) : loading || !data ? (
        <Loading />
      ) : data.length === 0 ? (
        <p className="muted">아직 학습할 키워드가 없습니다.</p>
      ) : (
        data.map((c) => (
          <section key={c.id} aria-label={c.name}>
            <h2>{c.name}</h2>
            <ul className="keyword-list">
              {c.keywords.map((k) => (
                <li key={k.id}>
                  <Link href={`/keyword/${encodeURIComponent(k.id)}`}>{k.name}</Link>
                </li>
              ))}
            </ul>
          </section>
        ))
      )}
    </>
  );
}

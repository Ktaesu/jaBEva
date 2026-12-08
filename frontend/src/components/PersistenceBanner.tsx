export default function PersistenceBanner({ persistent }: { persistent: boolean }) {
  if (persistent) return null;
  return <p className="notice">이 기기에서는 기록이 저장되지 않습니다</p>;
}

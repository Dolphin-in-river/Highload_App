import { useEffect, useState } from "react";
import type { LargeVolumeTrade } from "@/types";
import { fetchJson } from "@/api";

export default function LargeTradesTable() {
  const [data, setData] = useState<LargeVolumeTrade[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchJson<LargeVolumeTrade[]>("/large")
      .then(setData)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <p className="animate-pulse">Loading large trades…</p>;
  if (error) return <p className="text-red-500">{error}</p>;

  return (
    <div className="bg-white shadow rounded-2xl p-6 overflow-auto">
      <h2 className="text-xl font-medium mb-4">Large Volume Trades</h2>
      <table className="min-w-full text-sm">
        <thead>
          <tr className="text-left border-b">
            <th className="py-2 pr-4">Stock</th>
            <th className="py-2 pr-4">Shares</th>
            <th className="py-2 pr-4">Timestamp</th>
          </tr>
        </thead>
        <tbody>
          {data.map((row) => (
            <tr key={row.id} className="border-b last:border-none">
              <td className="py-2 pr-4">{row.stockId}</td>
              <td className="py-2 pr-4">{row.shareAmount.toLocaleString()}</td>
              <td className="py-2 pr-4">{new Date(row.timestamp).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

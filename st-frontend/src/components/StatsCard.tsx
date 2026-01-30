import { useState } from "react";
import { fetchJson } from "@/api";

export default function StatsCard() {
  const [stockId, setStockId] = useState(1);
  const [days, setDays] = useState(1);
  const [stats, setStats] = useState<{ min: number; max: number } | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const end = Date.now();
      const start = end - days * 86_400_000;
      const res = await fetchJson<{ min: number; max: number }>("/stats", {
        stockId,
        start,
        end,
      });
      setStats(res);
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    } catch (e: any) {
      setError(e.message ?? "Unknown error");
      setStats(null);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="bg-gradient-to-r from-primary-600 to-primary-500 text-white rounded-2xl shadow-xl p-8 w-full max-w-3xl mx-auto space-y-6">
      <div className="flex flex-wrap gap-6">
        <label className="flex flex-col text-sm">
          <span className="opacity-80 mb-1">Stock&nbsp;ID</span>
          <input
            type="number"
            value={stockId}
            onChange={(e) => setStockId(Number(e.target.value))}
            className="border-2 border-primary-500 rounded-lg px-3 py-1.5 text-slate-800 w-28"
          />
        </label>

        <label className="flex flex-col text-sm">
          <span className="opacity-80 mb-1">Period&nbsp;(days)</span>
          <input
            type="number"
            value={days}
            onChange={(e) => setDays(Number(e.target.value))}
            className="border-2 border-primary-500 rounded-lg px-3 py-1.5 text-slate-800 w-28"
          />
        </label>

        <button
          onClick={load}
          disabled={loading}
          className="self-end bg-primary-600 text-black font-semibold px-6 py-2 rounded-xl shadow hover:bg-primary-700 transition disabled:opacity-60"
        >
        {loading ? "Loading…" : "Get stats"}
      </button>
      </div>

      {error && <p className="text-red-200 text-sm">{error}</p>}

      {stats && (
        <div className="grid grid-cols-2 gap-8 text-center text-3xl font-semibold pt-2">
          <div>
            <span className="block text-xs font-bold tracking-wider uppercase opacity-80">
              Min
            </span>
            {stats.min}
          </div>
          <div>
            <span className="block text-xs font-bold tracking-wider uppercase opacity-80">
              Max
            </span>
            {stats.max}
          </div>
        </div>
      )}
    </div>
  );
}

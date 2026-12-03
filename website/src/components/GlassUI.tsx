import React from "react";
import { ArrowLeftRight, Sparkles, Verified, Globe } from "lucide-react";
import { DataSourceType, SearchDirection } from "../types/dictionary";

export const GlassCard: React.FC<{
  elevated?: boolean;
  className?: string;
  children: React.ReactNode;
}> = ({ elevated = false, className = "", children }) => (
  <div
    className={`${
      elevated ? "liquid-glass-elevated" : "liquid-glass"
    } rounded-3xl p-5 transition-all ${className}`}
  >
    {children}
  </div>
);

export const SourceBadge: React.FC<{ sourceType: DataSourceType }> = ({
  sourceType
}) => {
  if (sourceType === "AI_EXPLANATION") {
    return (
      <span className="inline-flex items-center gap-1.5 rounded-full border border-violet-400/35 bg-violet-500/15 px-3 py-1 text-xs font-semibold text-violet-300">
        <Sparkles className="h-3.5 w-3.5" />
        AI Explanation
      </span>
    );
  }
  if (sourceType === "ONLINE_API") {
    return (
      <span className="inline-flex items-center gap-1.5 rounded-full border border-sky-400/35 bg-sky-500/15 px-3 py-1 text-xs font-semibold text-sky-300">
        <Globe className="h-3.5 w-3.5" />
        Online Dictionary API
      </span>
    );
  }
  return (
    <span className="inline-flex items-center gap-1.5 rounded-full border border-emerald-400/35 bg-emerald-500/15 px-3 py-1 text-xs font-semibold text-emerald-300">
      <Verified className="h-3.5 w-3.5" />
      Offline Dictionary
    </span>
  );
};

export const DirectionPill: React.FC<{
  direction: SearchDirection;
  onToggle: () => void;
}> = ({ direction, onToggle }) => (
  <button
    type="button"
    onClick={onToggle}
    aria-label="Switch translation direction"
    className="inline-flex items-center gap-2 rounded-full border border-cyan-400/35 bg-cyan-500/15 px-3.5 py-1.5 text-xs font-semibold text-cyan-300 hover:bg-cyan-500/25 focus:outline-none focus:ring-2 focus:ring-cyan-400"
  >
    <ArrowLeftRight className="h-3.5 w-3.5" />
    <span>{direction === "EN_TO_BN" ? "English → বাংলা" : "বাংলা → English"}</span>
  </button>
);

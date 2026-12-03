import React from "react";
import { User } from "firebase/auth";
import {
  CheckCircle2,
  Cloud,
  LogIn,
  LogOut,
  ShieldCheck,
  Sparkles,
  User as UserIcon
} from "lucide-react";
import { DirectionPill, GlassCard } from "../components/GlassUI";
import {
  AppThemeMode,
  QuizResultRecord,
  UserPreferences,
  UserProfileData
} from "../types/dictionary";

export const UserProfilePage: React.FC<{
  user: User | null;
  profile: UserProfileData | null;
  isFirebaseConfigured: boolean;
  bookmarkCount: number;
  vocabCount: number;
  quizzes: QuizResultRecord[];
  authError: string | null;
  onSignIn: () => void;
  onSignOut: () => void;
}> = ({
  user,
  profile,
  isFirebaseConfigured,
  bookmarkCount,
  vocabCount,
  quizzes,
  authError,
  onSignIn,
  onSignOut
}) => (
  <div className="space-y-5">
    <GlassCard elevated>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className="flex h-12 w-12 items-center justify-center rounded-2xl border border-cyan-400/35 bg-cyan-500/15">
            <UserIcon className="h-6 w-6 text-cyan-300" />
          </div>
          <div>
            <h1 className="font-display text-2xl font-bold">
              {user?.displayName || profile?.displayName || "Guest Learner"}
            </h1>
            <p className="text-xs text-[var(--text-secondary)]">
              {user?.email || "Sign in with Google to sync bookmarks, vocabulary, and streaks with Android"}
            </p>
          </div>
        </div>
        {user ? (
          <button
            type="button"
            onClick={onSignOut}
            className="inline-flex items-center gap-2 rounded-2xl border border-rose-400/35 bg-rose-500/15 px-4 py-2 text-xs font-semibold text-rose-300"
          >
            <LogOut className="h-4 w-4" />
            Sign Out
          </button>
        ) : (
          <button
            type="button"
            onClick={onSignIn}
            className="inline-flex items-center gap-2 rounded-2xl bg-gradient-to-r from-sky-500 to-emerald-500 px-5 py-2.5 text-xs font-semibold text-slate-950"
          >
            <LogIn className="h-4 w-4" />
            Sign In with Google
          </button>
        )}
      </div>

      {!isFirebaseConfigured && (
        <p className="mt-3 rounded-xl border border-amber-400/30 bg-amber-500/10 p-3 text-xs text-amber-200">
          Firebase Web SDK keys are configured via <code>website/.env</code>. Offline dictionary,
          IndexedDB packs, flashcards, and quizzes work immediately even before configuring Web auth keys.
        </p>
      )}
      {authError && (
        <p className="mt-3 text-xs text-rose-400">{authError}</p>
      )}
    </GlassCard>

    <div className="grid gap-4 sm:grid-cols-3">
      <GlassCard>
        <p className="text-xs text-[var(--text-secondary)]">Saved Bookmarks</p>
        <p className="mt-1 font-display text-3xl font-bold text-amber-400">
          {bookmarkCount}
        </p>
      </GlassCard>
      <GlassCard>
        <p className="text-xs text-[var(--text-secondary)]">Vocabulary Cards</p>
        <p className="mt-1 font-display text-3xl font-bold text-emerald-400">
          {vocabCount}
        </p>
      </GlassCard>
      <GlassCard>
        <p className="text-xs text-[var(--text-secondary)]">Quizzes Completed</p>
        <p className="mt-1 font-display text-3xl font-bold text-cyan-400">
          {quizzes.length}
        </p>
      </GlassCard>
    </div>

    <GlassCard>
      <h2 className="flex items-center gap-2 font-display text-lg font-semibold">
        <Cloud className="h-5 w-5 text-cyan-400" />
        Cross-Platform Firebase Sync Status
      </h2>
      <p className="mt-2 text-xs text-[var(--text-secondary)]">
        Android APK and Website share Firebase project{" "}
        <code className="text-cyan-300">gen-lang-client-0741231968</code> and Firestore
        database{" "}
        <code className="text-cyan-300">
          ai-studio-android-ltdictio-19f5cedf-0a58-447b-9843-bd786f34d017
        </code>
        .
      </p>
    </GlassCard>
  </div>
);

export const SettingsPage: React.FC<{
  prefs: UserPreferences;
  onUpdatePrefs: (next: Partial<UserPreferences>) => void;
}> = ({ prefs, onUpdatePrefs }) => {
  const themes: { id: AppThemeMode; label: string }[] = [
    { id: "DARK_GLASS", label: "Dark Liquid Glass" },
    { id: "LIGHT_GLASS", label: "Light Liquid Glass" },
    { id: "AMOLED_BLACK", label: "AMOLED Black" },
    { id: "SYSTEM_DEFAULT", label: "System Default" }
  ];

  return (
    <div className="space-y-5">
      <GlassCard elevated>
        <h1 className="font-display text-2xl font-bold">Appearance & Preferences</h1>
        <p className="text-xs text-[var(--text-secondary)]">
          Customize Liquid Glass theme, accessibility motion, audio speed, and daily targets.
        </p>
      </GlassCard>

      <GlassCard>
        <h2 className="font-display text-lg font-semibold">Liquid Glass Theme Mode</h2>
        <div className="mt-3 grid gap-2.5 sm:grid-cols-2">
          {themes.map((t) => (
            <button
              key={t.id}
              type="button"
              onClick={() => onUpdatePrefs({ theme: t.id })}
              className={`flex items-center justify-between rounded-2xl border px-4 py-3 text-xs font-semibold ${
                prefs.theme === t.id
                  ? "border-cyan-400 bg-cyan-500/20 text-cyan-300"
                  : "border-white/10 bg-white/5"
              }`}
            >
              <span>{t.label}</span>
              {prefs.theme === t.id && <CheckCircle2 className="h-4 w-4" />}
            </button>
          ))}
        </div>
      </GlassCard>

      <GlassCard className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="text-sm font-semibold">Default Search Direction</h2>
            <p className="text-xs text-[var(--text-secondary)]">
              English → Bangla or Bangla → English on launch
            </p>
          </div>
          <DirectionPill
            direction={prefs.preferredLanguage}
            onToggle={() =>
              onUpdatePrefs({
                preferredLanguage:
                  prefs.preferredLanguage === "EN_TO_BN" ? "BN_TO_EN" : "EN_TO_BN"
              })
            }
          />
        </div>

        <label className="flex cursor-pointer items-center justify-between gap-3">
          <div>
            <p className="text-sm font-semibold">Reduced Motion</p>
            <p className="text-xs text-[var(--text-secondary)]">
              Minimizes UI transitions and backdrop animations
            </p>
          </div>
          <input
            type="checkbox"
            checked={prefs.reducedMotion}
            onChange={(e) => onUpdatePrefs({ reducedMotion: e.target.checked })}
            className="h-5 w-5 accent-cyan-400"
          />
        </label>

        <div>
          <div className="flex justify-between text-xs font-semibold">
            <span>Daily Word Goal</span>
            <span className="text-emerald-400">{prefs.learningGoal} words/day</span>
          </div>
          <input
            type="range"
            min={5}
            max={60}
            step={5}
            value={prefs.learningGoal}
            onChange={(e) =>
              onUpdatePrefs({ learningGoal: Number(e.target.value) })
            }
            className="mt-2 w-full accent-emerald-400"
          />
        </div>

        <div>
          <div className="flex justify-between text-xs font-semibold">
            <span>Pronunciation Speed</span>
            <span className="text-cyan-400">{prefs.speechRate.toFixed(2)}x</span>
          </div>
          <input
            type="range"
            min={0.75}
            max={1.5}
            step={0.25}
            value={prefs.speechRate}
            onChange={(e) =>
              onUpdatePrefs({ speechRate: Number(e.target.value) })
            }
            className="mt-2 w-full accent-cyan-400"
          />
        </div>
      </GlassCard>
    </div>
  );
};

export const AboutPage: React.FC = () => (
  <div className="space-y-5">
    <GlassCard elevated>
      <p className="text-xs font-bold uppercase tracking-widest text-cyan-400">
        LT Dictionary Ecosystem
      </p>
      <h1 className="mt-1 font-display text-3xl font-bold">LT Dictionary</h1>
      <p className="mt-1 text-sm text-emerald-400">
        Words. Meaning. Knowledge.
      </p>
      <p className="mt-3 text-sm text-[var(--text-secondary)]">
        Developed by <strong>LT Tapu Sutradhar</strong>. LT Dictionary unites a native
        Android Jetpack Compose application and a responsive React PWA around one
        shared Firebase Firestore backend, SM-2 spaced repetition engine, and verified
        English–Bangla lexical providers.
      </p>
    </GlassCard>

    <div className="grid gap-4 md:grid-cols-2">
      <GlassCard>
        <ShieldCheck className="h-5 w-5 text-emerald-400" />
        <h2 className="mt-2 font-display text-lg font-semibold">
          Data Accuracy Guarantee
        </h2>
        <p className="mt-1 text-xs text-[var(--text-secondary)]">
          Verified dictionary entries from Offline Packs and the Free Dictionary API
          are always labeled separately from Gemini AI explanations so learners never
          confuse generative insights with curated lexical definitions.
        </p>
      </GlassCard>
      <GlassCard>
        <Sparkles className="h-5 w-5 text-violet-400" />
        <h2 className="mt-2 font-display text-lg font-semibold">
          Server-Side AI & Privacy
        </h2>
        <p className="mt-1 text-xs text-[var(--text-secondary)]">
          On the website, Gemini AI Translator and AI Explanations execute exclusively
          through authenticated Firebase Cloud Functions with rate limiting. User data
          is isolated under per-user zero-trust Firestore rules.
        </p>
      </GlassCard>
    </div>
  </div>
);

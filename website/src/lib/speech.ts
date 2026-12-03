export type VoiceAccent = "en-US" | "en-GB" | "bn-BD";

export function speakText(
  text: string,
  accent: VoiceAccent = "en-US",
  rate = 1.0,
  audioUrl?: string
): string | null {
  if (!text.trim()) return null;

  if (audioUrl && accent === "en-US" && typeof Audio !== "undefined") {
    try {
      const audio = new Audio(audioUrl);
      audio.playbackRate = rate;
      void audio.play().catch(() => {
        triggerSpeechSynthesis(text, accent, rate);
      });
      return null;
    } catch {
      // Fallback to speechSynthesis
    }
  }

  return triggerSpeechSynthesis(text, accent, rate);
}

function triggerSpeechSynthesis(
  text: string,
  accent: VoiceAccent,
  rate: number
): string | null {
  if (typeof window === "undefined" || !("speechSynthesis" in window)) {
    return "Speech synthesis is unavailable in this browser.";
  }
  try {
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.lang = accent;
    utterance.rate = Math.min(1.6, Math.max(0.6, rate));
    const voices = window.speechSynthesis.getVoices();
    const matched =
      voices.find((v) => v.lang.toLowerCase() === accent.toLowerCase()) ||
      voices.find((v) => v.lang.toLowerCase().startsWith(accent.slice(0, 2)));
    if (matched) utterance.voice = matched;
    window.speechSynthesis.speak(utterance);
    return null;
  } catch {
    return "Unable to play audio in this browser.";
  }
}

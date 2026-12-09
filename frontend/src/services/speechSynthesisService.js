/**
 * Speech Synthesis (TTS) Service Interface & Browser-Native Provider
 *
 * Decoupled behind a provider contract so cloud TTS (e.g., Google Cloud TTS,
 * ElevenLabs, OpenAI TTS) can be plugged in later without changing UI code.
 *
 * NOTE: Browser-native speechSynthesis support, voice availability, autoplay
 * policies, and audio continuity differ across browsers and operating systems.
 */

export class SpeechSynthesisProvider {
  getCapabilities() {
    throw new Error('getCapabilities() must be implemented by TTS provider');
  }
  getVoices() {
    throw new Error('getVoices() must be implemented by TTS provider');
  }
  onVoicesChanged(_callback) {
    throw new Error('onVoicesChanged() must be implemented by TTS provider');
  }
  warmUp() {}
  speak(_text, _options, _callbacks) {
    throw new Error('speak() must be implemented by TTS provider');
  }
  pause() {
    throw new Error('pause() must be implemented by TTS provider');
  }
  resume() {
    throw new Error('resume() must be implemented by TTS provider');
  }
  stop() {
    throw new Error('stop() must be implemented by TTS provider');
  }
  isSpeaking() {
    throw new Error('isSpeaking() must be implemented by TTS provider');
  }
}

export class BrowserSpeechSynthesisProvider extends SpeechSynthesisProvider {
  constructor() {
    super();
    this.activeUtterance = null;
    this.speakingFlag = false;
    this.pausedFlag = false;
    this.speakTimer = null;
    this.playbackToken = 0;
  }

  getCapabilities() {
    const isSupported =
      typeof window !== 'undefined' &&
      'speechSynthesis' in window &&
      typeof window.SpeechSynthesisUtterance === 'function';

    return {
      providerName: 'Browser Web Speech Synthesis',
      isSupported,
      limitationNotice:
        'Browser-native Text-to-Speech relies on local OS/browser voices and autoplay policies; behavior varies across Chrome, Edge, Firefox, and Safari.',
    };
  }

  getVoices() {
    if (!this.getCapabilities().isSupported) return [];
    try {
      const voices = window.speechSynthesis.getVoices() || [];
      return [...voices].sort((a, b) => {
        const aEn = a.lang?.toLowerCase().startsWith('en') ? 0 : 1;
        const bEn = b.lang?.toLowerCase().startsWith('en') ? 0 : 1;
        if (aEn !== bEn) return aEn - bEn;
        const aNat = /natural|google|microsoft|samantha|aria|jenny|neerja|prabhat/i.test(a.name) ? 0 : 1;
        const bNat = /natural|google|microsoft|samantha|aria|jenny|neerja|prabhat/i.test(b.name) ? 0 : 1;
        return aNat - bNat;
      });
    } catch {
      return [];
    }
  }

  onVoicesChanged(callback) {
    if (!this.getCapabilities().isSupported || typeof callback !== 'function') return () => {};
    const handler = () => callback(this.getVoices());
    try {
      window.speechSynthesis.addEventListener?.('voiceschanged', handler);
      return () => window.speechSynthesis.removeEventListener?.('voiceschanged', handler);
    } catch {
      return () => {};
    }
  }

  /**
   * Call inside a synchronous user click/submit handler so browsers that restrict
   * async speech after `await` allow subsequent AI voice playback.
   */
  warmUp() {
    if (!this.getCapabilities().isSupported) return;
    try {
      window.speechSynthesis.resume();
      if (!window.speechSynthesis.speaking) {
        const silent = new window.SpeechSynthesisUtterance(' ');
        silent.volume = 0;
        silent.rate = 2;
        window.speechSynthesis.speak(silent);
      }
    } catch {}
  }

  isSpeaking() {
    if (!this.getCapabilities().isSupported) return false;
    return this.speakingFlag || window.speechSynthesis.speaking;
  }

  _splitIntoChunks(text, maxLen = 190) {
    const sentences = text.match(/[^.!?\n]+[.!?\n]*/g) || [text];
    const chunks = [];
    let current = '';
    for (const s of sentences) {
      const trimmed = s.trim();
      if (!trimmed) continue;
      if ((current + ' ' + trimmed).trim().length <= maxLen) {
        current = (current + ' ' + trimmed).trim();
      } else {
        if (current) chunks.push(current);
        current = trimmed;
      }
    }
    if (current) chunks.push(current);
    return chunks.length ? chunks : [text];
  }

  _pickVoice(voiceURI) {
    const voices = this.getVoices();
    if (!voices.length) return null;
    if (voiceURI) {
      const exact = voices.find((v) => v.voiceURI === voiceURI);
      if (exact) return exact;
    }
    return (
      voices.find((v) => v.lang?.toLowerCase().startsWith('en') && /natural|google|microsoft|neerja|aria|jenny/i.test(v.name)) ||
      voices.find((v) => v.lang?.toLowerCase().startsWith('en')) ||
      voices[0]
    );
  }

  speak(text, options = {}, callbacks = {}) {
    if (!this.getCapabilities().isSupported) {
      callbacks.onUnsupported?.('Text-to-Speech is not supported in this browser.');
      return false;
    }

    const cleanText = (text || '').replace(/[*_`#]/g, '').replace(/\s+/g, ' ').trim();
    if (!cleanText) {
      callbacks.onEnd?.();
      return false;
    }

    // Cancel active speech and bump token so stale callbacks are ignored
    this.stop();
    const myToken = ++this.playbackToken;

    const { rate = 1.0, pitch = 1.0, volume = 1.0, lang = 'en-US', voiceURI = '' } = options;
    const chunks = this._splitIntoChunks(cleanText);
    const chosenVoice = this._pickVoice(voiceURI);

    const speakChunkAt = (index) => {
      if (myToken !== this.playbackToken) return;
      if (index >= chunks.length) {
        this.speakingFlag = false;
        this.pausedFlag = false;
        this.activeUtterance = null;
        callbacks.onEnd?.();
        return;
      }

      const utterance = new window.SpeechSynthesisUtterance(chunks[index]);
      utterance.rate = Math.max(0.5, Math.min(2, rate));
      utterance.pitch = Math.max(0.5, Math.min(2, pitch));
      utterance.volume = Math.max(0, Math.min(1, volume));
      utterance.lang = chosenVoice?.lang || lang;
      if (chosenVoice) utterance.voice = chosenVoice;

      this.activeUtterance = utterance;
      this.speakingFlag = true;
      this.pausedFlag = false;

      utterance.onstart = () => {
        if (myToken !== this.playbackToken) return;
        this.speakingFlag = true;
        if (index === 0) callbacks.onStart?.(chunks[index]);
        callbacks.onChunk?.(chunks[index], index, chunks.length);
      };

      utterance.onend = () => {
        if (myToken !== this.playbackToken) return;
        speakChunkAt(index + 1);
      };

      utterance.onerror = (event) => {
        if (myToken !== this.playbackToken) return;
        const errCode = event?.error || 'unknown';
        this.speakingFlag = false;
        this.pausedFlag = false;
        this.activeUtterance = null;

        if (errCode === 'interrupted' || errCode === 'canceled') {
          callbacks.onInterrupted?.();
          return;
        }
        if (errCode === 'not-allowed') {
          callbacks.onAutoplayBlocked?.('Browser blocked automatic audio playback. Click "Read Aloud" to listen.');
          return;
        }
        callbacks.onError?.(`Speech synthesis error (${errCode}).`);
      };

      try {
        window.speechSynthesis.resume();
        window.speechSynthesis.speak(utterance);
      } catch (err) {
        this.speakingFlag = false;
        this.activeUtterance = null;
        callbacks.onError?.(err?.message || 'Unable to start audio playback.');
      }
    };

    // Short delay prevents Chrome/Edge from cancelling the new utterance right after stop()
    this.speakTimer = setTimeout(() => {
      this.speakTimer = null;
      speakChunkAt(0);
    }, 65);

    return true;
  }

  pause() {
    if (!this.getCapabilities().isSupported) return;
    try {
      window.speechSynthesis.pause();
      this.pausedFlag = true;
    } catch {}
  }

  resume() {
    if (!this.getCapabilities().isSupported) return;
    try {
      window.speechSynthesis.resume();
      this.pausedFlag = false;
    } catch {}
  }

  stop() {
    this.playbackToken++;
    if (this.speakTimer) {
      clearTimeout(this.speakTimer);
      this.speakTimer = null;
    }
    this.speakingFlag = false;
    this.pausedFlag = false;
    this.activeUtterance = null;
    if (this.getCapabilities().isSupported) {
      try {
        window.speechSynthesis.cancel();
      } catch {}
    }
  }
}

export function createSpeechSynthesisService(customProvider = null) {
  return customProvider || new BrowserSpeechSynthesisProvider();
}

/**
 * Speech Recognition (STT) Service Interface & Browser-Native Provider
 *
 * Designed behind an abstract provider contract so a cloud STT provider
 * (e.g., Whisper, Deepgram, Google Cloud STT) can replace the browser-native
 * implementation without modifying UI components.
 *
 * NOTE: Browser-native Web Speech API does NOT guarantee uniform real-time
 * or cross-browser support (varies by browser engine, OS, and network).
 */

export const STT_ERROR_MESSAGES = {
  'not-allowed':
    'Microphone permission was denied. Click the lock/mic icon next to the URL in your browser address bar, set Microphone to "Allow", and try again.',
  'service-not-allowed':
    'Speech recognition service is blocked by browser or system privacy settings. You can continue using the manual text input below.',
  'no-speech':
    'No speech was detected before the silence timeout. Please speak clearly closer to your mic or type your answer manually.',
  'audio-capture':
    'No working microphone was detected. Check that your mic is plugged in and not exclusively used by another app.',
  network:
    'Speech recognition encountered a network issue with the browser speech service. Please retry or use manual text input.',
  aborted: 'Voice recording stopped.',
  unsupported:
    'Live Speech Recognition is not supported in this browser. Best supported in desktop Chrome or Edge; manual text input is always ready.',
};

/**
 * Abstract STT Provider Interface (contract for Browser or Cloud providers)
 */
export class SpeechRecognitionProvider {
  getCapabilities() {
    throw new Error('getCapabilities() must be implemented by STT provider');
  }
  async checkPermission() {
    throw new Error('checkPermission() must be implemented by STT provider');
  }
  async requestMicrophonePermission() {
    throw new Error('requestMicrophonePermission() must be implemented by STT provider');
  }
  start(_options, _callbacks) {
    throw new Error('start() must be implemented by STT provider');
  }
  stop() {
    throw new Error('stop() must be implemented by STT provider');
  }
  abort() {
    throw new Error('abort() must be implemented by STT provider');
  }
}

export class BrowserSpeechRecognitionProvider extends SpeechRecognitionProvider {
  constructor() {
    super();
    this.recognition = null;
    this.isListening = false;
    this.silenceTimer = null;
    this.maxDurationTimer = null;
  }

  _getRecognitionConstructor() {
    if (typeof window === 'undefined') return null;
    return window.SpeechRecognition || window.webkitSpeechRecognition || null;
  }

  getCapabilities() {
    const RecognitionCtor = this._getRecognitionConstructor();
    const hasMediaDevices =
      typeof navigator !== 'undefined' &&
      !!navigator.mediaDevices &&
      typeof navigator.mediaDevices.getUserMedia === 'function';

    return {
      providerName: 'Browser Web Speech API',
      isSupported: !!RecognitionCtor,
      hasMediaDevices,
      supportsInterimResults: !!RecognitionCtor,
      limitationNotice:
        'Browser-native speech recognition does not guarantee consistent cross-browser or offline support (works best in Chrome/Edge; Firefox/some mobile browsers may be unsupported). Manual text input is always available.',
    };
  }

  async checkPermission() {
    if (!this.getCapabilities().isSupported) return 'unsupported';
    if (typeof navigator === 'undefined' || !navigator.permissions?.query) {
      return 'prompt';
    }
    try {
      const status = await navigator.permissions.query({ name: 'microphone' });
      return status.state; // 'granted' | 'denied' | 'prompt'
    } catch {
      return 'prompt';
    }
  }

  async requestMicrophonePermission() {
    if (
      typeof navigator === 'undefined' ||
      !navigator.mediaDevices ||
      typeof navigator.mediaDevices.getUserMedia !== 'function'
    ) {
      return {
        granted: false,
        state: 'unsupported',
        message: 'Browser microphone access API (getUserMedia) is unavailable in this environment.',
      };
    }

    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      // Release the probe stream immediately so SpeechRecognition can acquire audio cleanly.
      stream.getTracks().forEach((t) => t.stop());
      return { granted: true, state: 'granted', message: 'Microphone access granted.' };
    } catch (err) {
      const name = err?.name || '';
      if (name === 'NotAllowedError' || name === 'PermissionDeniedError') {
        return {
          granted: false,
          state: 'denied',
          message: STT_ERROR_MESSAGES['not-allowed'],
        };
      }
      if (name === 'NotFoundError' || name === 'DevicesNotFoundError') {
        return {
          granted: false,
          state: 'error',
          message: STT_ERROR_MESSAGES['audio-capture'],
        };
      }
      return {
        granted: false,
        state: 'error',
        message: err?.message || 'Unable to access microphone.',
      };
    }
  }

  _clearTimers() {
    if (this.silenceTimer) {
      clearTimeout(this.silenceTimer);
      this.silenceTimer = null;
    }
    if (this.maxDurationTimer) {
      clearTimeout(this.maxDurationTimer);
      this.maxDurationTimer = null;
    }
  }

  start(options = {}, callbacks = {}) {
    const RecognitionCtor = this._getRecognitionConstructor();
    if (!RecognitionCtor) {
      callbacks.onError?.('unsupported', STT_ERROR_MESSAGES.unsupported);
      return false;
    }

    // Stop any prior session cleanly before starting a new one
    this.abort();

    const {
      lang = 'en-US',
      continuous = true,
      interimResults = true,
      silenceTimeoutMs = 10000,
      maxDurationMs = 90000,
    } = options;

    const recognition = new RecognitionCtor();
    recognition.lang = lang;
    recognition.continuous = continuous;
    recognition.interimResults = interimResults;
    recognition.maxAlternatives = 1;

    this.recognition = recognition;
    this.isListening = true;

    let receivedAnySpeech = false;

    const resetSilenceTimer = () => {
      if (this.silenceTimer) clearTimeout(this.silenceTimer);
      if (silenceTimeoutMs > 0) {
        this.silenceTimer = setTimeout(() => {
          if (this.isListening) {
            callbacks.onSilenceTimeout?.(
              receivedAnySpeech
                ? 'Silence detected — stopped recording automatically.'
                : STT_ERROR_MESSAGES['no-speech']
            );
            this.stop();
          }
        }, silenceTimeoutMs);
      }
    };

    if (maxDurationMs > 0) {
      this.maxDurationTimer = setTimeout(() => {
        if (this.isListening) {
          callbacks.onTimeout?.('Max recording duration reached — stopped recording.');
          this.stop();
        }
      }, maxDurationMs);
    }

    recognition.onstart = () => {
      resetSilenceTimer();
      callbacks.onStart?.();
    };

    recognition.onresult = (event) => {
      resetSilenceTimer();
      let finalChunk = '';
      let interimChunk = '';

      for (let i = event.resultIndex; i < event.results.length; i++) {
        const res = event.results[i];
        const transcript = res[0]?.transcript || '';
        if (res.isFinal) {
          finalChunk += transcript + ' ';
        } else {
          interimChunk += transcript;
        }
      }

      if (finalChunk.trim() || interimChunk.trim()) {
        receivedAnySpeech = true;
      }

      if (interimChunk) {
        callbacks.onInterimResult?.(interimChunk.trim());
      }
      if (finalChunk.trim()) {
        callbacks.onFinalResult?.(finalChunk.trim());
      }
    };

    recognition.onerror = (event) => {
      const code = event?.error || 'unknown';
      const friendly = STT_ERROR_MESSAGES[code] || `Speech recognition error (${code}). Please try again or type manually.`;
      this._clearTimers();
      this.isListening = false;
      callbacks.onError?.(code, friendly);
    };

    recognition.onend = () => {
      this._clearTimers();
      const wasListening = this.isListening;
      this.isListening = false;
      callbacks.onEnd?.({ wasListening, receivedAnySpeech });
    };

    try {
      recognition.start();
      return true;
    } catch (err) {
      this._clearTimers();
      this.isListening = false;
      callbacks.onError?.('start-failed', err?.message || 'Failed to start speech recognition.');
      return false;
    }
  }

  stop() {
    this._clearTimers();
    this.isListening = false;
    if (this.recognition) {
      try {
        this.recognition.stop();
      } catch {}
    }
  }

  abort() {
    this._clearTimers();
    this.isListening = false;
    if (this.recognition) {
      try {
        this.recognition.abort();
      } catch {}
      this.recognition = null;
    }
  }
}

export function createSpeechRecognitionService(customProvider = null) {
  return customProvider || new BrowserSpeechRecognitionProvider();
}

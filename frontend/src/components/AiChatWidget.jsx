import React, { useState, useEffect, useRef, useMemo } from 'react';
import api from '../services/api';
import { createSpeechRecognitionService } from '../services/speechRecognitionService';
import { createSpeechSynthesisService } from '../services/speechSynthesisService';
import { Send, Bot, Sparkles, User, RefreshCw, X, Mic, MicOff, Volume2, VolumeX, Square, Copy, Check, RotateCcw } from 'lucide-react';

export default function AiChatWidget({ embedded = false, targetCareer = "Software Engineer", readinessScore = 50, onClose }) {
  const sttRef = useRef(null);
  const ttsRef = useRef(null);
  if (!sttRef.current) sttRef.current = createSpeechRecognitionService();
  if (!ttsRef.current) ttsRef.current = createSpeechSynthesisService();
  const sttCaps = useMemo(() => sttRef.current.getCapabilities(), []);
  const ttsCaps = useMemo(() => ttsRef.current.getCapabilities(), []);

  const createInitialGreeting = () => ({
    sender: 'ai',
    text: `Hello! I'm your SkillForge Global AI Assistant. Ask me anything — live time/date, quick math, coding & DSA concepts, general world knowledge, or personalized guidance for your ${targetCareer} path!`,
    provider: 'GLOBAL_AI',
    timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  });

  const [messages, setMessages] = useState([createInitialGreeting]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [copiedIdx, setCopiedIdx] = useState(null);
  const [isRecording, setIsRecording] = useState(false);
  const [interimText, setInterimText] = useState('');
  const [isSpeaking, setIsSpeaking] = useState(false);
  const [autoSpeak, setAutoSpeak] = useState(true);
  const inFlightRef = useRef(false);
  const chatContainerRef = useRef(null);

  useEffect(() => {
    return () => {
      sttRef.current?.abort();
      ttsRef.current?.stop();
    };
  }, []);

  const sampleQuestions = [
    "My full status & solution",
    "What is my resume ATS score?",
    "My today targets & streak",
    "SQL vs NoSQL",
    "Write binary search code",
    "What is time now?"
  ];

  const scrollToBottom = () => {
    if (chatContainerRef.current) {
      chatContainerRef.current.scrollTop = chatContainerRef.current.scrollHeight;
    }
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages, loading]);

  const speakReply = (text) => {
    if (!ttsCaps.isSupported || !text?.trim()) return;
    ttsRef.current.speak(
      text,
      { rate: 1.0, lang: 'en-US' },
      {
        onStart: () => setIsSpeaking(true),
        onEnd: () => setIsSpeaking(false),
        onInterrupted: () => setIsSpeaking(false),
        onAutoplayBlocked: () => setIsSpeaking(false),
        onError: () => setIsSpeaking(false),
      }
    );
  };

  const stopSpeaking = () => {
    ttsRef.current.stop();
    setIsSpeaking(false);
  };

  const toggleVoiceInput = async () => {
    if (!sttCaps.isSupported) {
      setError('Speech recognition is unavailable in this browser. Please type your message.');
      return;
    }
    if (isRecording) {
      sttRef.current.stop();
      setIsRecording(false);
      setInterimText('');
      return;
    }

    if (isSpeaking) stopSpeaking();
    setError('');

    const perm = await sttRef.current.checkPermission();
    if (perm !== 'granted') {
      const req = await sttRef.current.requestMicrophonePermission();
      if (!req.granted) {
        setError(req.message);
        return;
      }
    }

    sttRef.current.start(
      { lang: 'en-US', continuous: false, interimResults: true, silenceTimeoutMs: 8000 },
      {
        onStart: () => setIsRecording(true),
        onInterimResult: (chunk) => setInterimText(chunk),
        onFinalResult: (chunk) => {
          setInterimText('');
          setInput((prev) => (prev.trim() ? `${prev.trim()} ${chunk}` : chunk));
        },
        onSilenceTimeout: (msg) => {
          setIsRecording(false);
          setInterimText('');
          setError(msg);
        },
        onError: (code, msg) => {
          setIsRecording(false);
          setInterimText('');
          if (code !== 'aborted') setError(msg);
        },
        onEnd: () => {
          setIsRecording(false);
          setInterimText('');
        },
      }
    );
  };

  const handleSendMessage = async (textToSend) => {
    const query = (textToSend || input).trim();
    if (!query || inFlightRef.current) return;

    inFlightRef.current = true;
    ttsRef.current.warmUp();
    if (isRecording) {
      sttRef.current.stop();
      setIsRecording(false);
      setInterimText('');
    }
    stopSpeaking();

    const userMsg = {
      sender: 'user',
      text: query,
      timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
    };

    const recentHistory = messages.slice(-6).map((m) => ({
      sender: m.sender,
      text: m.text
    }));

    setMessages(prev => [...prev, userMsg]);
    if (!textToSend) setInput('');
    setLoading(true);
    setError('');

    try {
      const res = await api.post('/api/auth/ai-chat', {
        message: query,
        targetCareer: targetCareer,
        readinessScore: readinessScore,
        history: recentHistory
      });

      const replyText = res.data.answer || "I have processed your query.";
      const aiMsg = {
        sender: 'ai',
        text: replyText,
        provider: res.data.provider || 'GLOBAL_AI',
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
      };
      setMessages(prev => [...prev, aiMsg]);
      if (autoSpeak) speakReply(replyText);
    } catch (err) {
      setError('Unable to reach AI Assistant. Please check your network or try again.');
      setMessages(prev => [...prev, {
        sender: 'ai',
        text: "I encountered an error connecting to the AI service. Using fallback career guidance: focus on completing core skill gaps and daily target streaks.",
        provider: 'FALLBACK',
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
      }]);
    } finally {
      inFlightRef.current = false;
      setLoading(false);
    }
  };

  const handleKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSendMessage();
    }
  };

  return (
    <div className={`flex flex-col bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl shadow-lg ${embedded ? 'h-[440px]' : 'h-[520px] w-full max-w-md'}`}>
      
      {/* Top Header */}
      <div className="flex items-center justify-between px-4 py-3 border-b border-gray-200 dark:border-gray-700 bg-gradient-to-r from-blue-600 to-indigo-700 text-white rounded-t-2xl">
        <div className="flex items-center gap-2.5">
          <div className="p-1.5 bg-white/20 rounded-lg">
            <Bot className="w-5 h-5 text-white" />
          </div>
          <div>
            <h3 className="text-sm font-bold flex items-center gap-1.5">
              SkillForge AI Assistant
              <Sparkles className="w-3.5 h-3.5 text-yellow-300 fill-current" />
            </h3>
            <p className="text-[10px] text-blue-100">Global Q&A • Coding • Career Mentor</p>
          </div>
        </div>
        <div className="flex items-center gap-1.5">
          <button
            type="button"
            onClick={() => {
              stopSpeaking();
              setMessages([createInitialGreeting()]);
            }}
            title="Clear Chat"
            className="p-1.5 text-white/80 hover:text-white hover:bg-white/15 rounded-lg transition-colors"
          >
            <RotateCcw className="w-3.5 h-3.5" />
          </button>
          {ttsCaps.isSupported && (
            <button
              type="button"
              onClick={() => {
                if (isSpeaking) stopSpeaking();
                setAutoSpeak(v => !v);
              }}
              title={autoSpeak ? 'Mute AI Voice' : 'Enable AI Voice'}
              className="p-1.5 text-white/85 hover:text-white hover:bg-white/15 rounded-lg transition-colors"
            >
              {autoSpeak ? <Volume2 className="w-4 h-4" /> : <VolumeX className="w-4 h-4" />}
            </button>
          )}
          {isSpeaking && (
            <button
              type="button"
              onClick={stopSpeaking}
              title="Stop AI Voice"
              className="px-2 py-1 bg-rose-500 hover:bg-rose-600 text-white rounded-lg text-[10px] font-bold flex items-center gap-1"
            >
              <Square className="w-2.5 h-2.5 fill-white" />Stop
            </button>
          )}
          {!embedded && onClose && (
            <button onClick={onClose} className="p-1 text-white/80 hover:text-white hover:bg-white/10 rounded-lg transition-colors">
              <X className="w-5 h-5" />
            </button>
          )}
        </div>
      </div>

      {/* Messages List */}
      <div ref={chatContainerRef} className="flex-1 overflow-y-auto p-4 space-y-3.5 text-sm">
        {messages.map((msg, idx) => (
          <div key={idx} className={`flex gap-2.5 ${msg.sender === 'user' ? 'justify-end' : 'justify-start'}`}>
            {msg.sender === 'ai' && (
              <div className="w-7 h-7 rounded-full bg-blue-100 dark:bg-blue-950/40 text-blue-600 dark:text-blue-400 flex items-center justify-center shrink-0 mt-0.5 border border-blue-200 dark:border-blue-800">
                <Bot className="w-4 h-4" />
              </div>
            )}
            
            <div className={`max-w-[82%] rounded-2xl p-3 shadow-xs ${
              msg.sender === 'user'
                ? 'bg-blue-600 text-white rounded-tr-xs'
                : 'bg-gray-100 dark:bg-gray-700/70 text-gray-800 dark:text-gray-100 rounded-tl-xs border border-gray-200/50 dark:border-gray-600/50'
            }`}>
              <p className="text-xs leading-relaxed whitespace-pre-wrap">{msg.text}</p>
              <div className="flex items-center justify-between gap-2 mt-1.5 text-[9px] opacity-75">
                <span>{msg.timestamp}</span>
                {msg.sender === 'ai' && (
                  <div className="flex items-center gap-1.5">
                    {ttsCaps.isSupported && (
                      <button
                        type="button"
                        onClick={() => { ttsRef.current.warmUp(); speakReply(msg.text); }}
                        className="hover:underline flex items-center gap-0.5 font-semibold"
                        title="Read aloud"
                      >
                        <Volume2 className="w-3 h-3" />Listen
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={() => {
                        navigator.clipboard?.writeText(msg.text);
                        setCopiedIdx(idx);
                        setTimeout(() => setCopiedIdx(null), 1500);
                      }}
                      className="hover:underline flex items-center gap-0.5 font-semibold"
                      title="Copy reply"
                    >
                      {copiedIdx === idx ? <Check className="w-3 h-3 text-emerald-500" /> : <Copy className="w-3 h-3" />}
                      {copiedIdx === idx ? 'Copied' : 'Copy'}
                    </button>
                    <span className={`px-1.5 py-0.5 rounded font-mono font-bold ${
                      msg.provider === 'REAL_GEMINI'
                        ? 'bg-blue-200/60 dark:bg-blue-900/60 text-blue-800 dark:text-blue-200'
                        : 'bg-indigo-100 dark:bg-indigo-900/50 text-indigo-700 dark:text-indigo-200'
                    }`}>
                      {msg.provider === 'REAL_GEMINI' ? 'Gemini AI' : msg.provider === 'GLOBAL_AI' ? 'Global AI' : 'Smart AI'}
                    </span>
                  </div>
                )}
              </div>
            </div>

            {msg.sender === 'user' && (
              <div className="w-7 h-7 rounded-full bg-indigo-600 text-white flex items-center justify-center shrink-0 mt-0.5">
                <User className="w-4 h-4" />
              </div>
            )}
          </div>
        ))}

        {loading && (
          <div className="flex gap-2.5 items-center text-gray-500 dark:text-gray-400">
            <div className="w-7 h-7 rounded-full bg-blue-100 dark:bg-blue-950/40 text-blue-600 flex items-center justify-center shrink-0">
              <Bot className="w-4 h-4 animate-bounce" />
            </div>
            <div className="bg-gray-100 dark:bg-gray-700/70 p-3 rounded-2xl rounded-tl-xs text-xs flex items-center gap-2">
              <RefreshCw className="w-3.5 h-3.5 animate-spin text-blue-600" />
              Thinking & generating response...
            </div>
          </div>
        )}
      </div>

      {/* Quick Suggestion Pills */}
      <div className="px-3 py-1.5 border-t border-gray-150 dark:border-gray-700 bg-gray-50/50 dark:bg-gray-800/50 flex gap-1.5 overflow-x-auto text-[11px] scrollbar-none">
        {sampleQuestions.map((q, i) => (
          <button
            key={i}
            onClick={() => handleSendMessage(q)}
            disabled={loading}
            className="whitespace-nowrap bg-white dark:bg-gray-700 text-blue-600 dark:text-blue-300 border border-gray-200 dark:border-gray-600 hover:bg-blue-50 dark:hover:bg-gray-600 px-2.5 py-1 rounded-full text-[10px] font-medium transition-colors shrink-0"
          >
            {q}
          </button>
        ))}
      </div>

      {(error || isRecording) && (
        <div className={`px-3 py-1.5 text-[11px] border-t ${isRecording ? 'bg-slate-900 text-emerald-300 border-emerald-700' : 'bg-rose-50 text-rose-700 border-rose-200'}`}>
          {isRecording
            ? (interimText ? `Listening: "${interimText}"` : 'Listening… speak clearly')
            : error}
        </div>
      )}

      {/* Input Form */}
      <form onSubmit={(e) => { e.preventDefault(); handleSendMessage(); }} className="p-2.5 border-t border-gray-200 dark:border-gray-700 flex items-center gap-2 bg-white dark:bg-gray-800 rounded-b-2xl">
        {sttCaps.isSupported && (
          <button
            type="button"
            onClick={toggleVoiceInput}
            disabled={loading}
            title={isRecording ? 'Stop Voice Recording' : 'Speak Message'}
            className={`p-2 rounded-xl transition-colors shrink-0 ${
              isRecording
                ? 'bg-rose-600 text-white animate-pulse'
                : 'bg-gray-100 dark:bg-gray-700 text-gray-600 dark:text-gray-300 hover:bg-indigo-50 hover:text-indigo-600'
            }`}
          >
            {isRecording ? <MicOff className="w-4 h-4" /> : <Mic className="w-4 h-4" />}
          </button>
        )}
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder="Ask anything — time, math, coding, general knowledge, career..."
          disabled={loading}
          className="flex-1 bg-gray-50 dark:bg-gray-700/50 border border-gray-200 dark:border-gray-600 text-gray-800 dark:text-white px-3 py-2 rounded-xl text-xs focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
        <button
          type="submit"
          disabled={loading || !input.trim()}
          className="p-2 bg-blue-600 hover:bg-blue-700 disabled:opacity-50 text-white rounded-xl transition-colors shrink-0"
        >
          <Send className="w-4 h-4" />
        </button>
      </form>

    </div>
  );
}

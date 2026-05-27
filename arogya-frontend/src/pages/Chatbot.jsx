import React, { useState, useRef, useEffect } from 'react';
import Layout from '../components/Layout';
import { useAuth } from '../context/AuthContext';
import { FaRobot, FaUser, FaPaperPlane, FaTrash } from 'react-icons/fa';
import axios from 'axios';

/**
 * AI Mental Health Chatbot page.
 *
 * Uses OpenAI Chat Completions API (gpt-3.5-turbo).
 * To enable: set REACT_APP_OPENAI_API_KEY in your .env file.
 *
 * Falls back to a built-in rule-based responder when no API key is set,
 * so the UI is always functional during development.
 */

// ─── Built-in rule-based fallback responses ───────────────────────────────
const FALLBACK_RESPONSES = [
  { keywords: ['sad', 'depressed', 'unhappy', 'hopeless'],
    reply: "I'm really sorry you're feeling this way. It takes courage to acknowledge these feelings. Remember, you're not alone — many people go through difficult times. Have you considered speaking with one of our counselors? They can provide professional support tailored to you. 💙" },
  { keywords: ['anxious', 'anxiety', 'worried', 'panic', 'nervous'],
    reply: "Anxiety can feel overwhelming, but there are effective techniques to manage it. Try the 4-7-8 breathing technique: inhale for 4 seconds, hold for 7, exhale for 8. This activates your body's relaxation response. Would you like to explore more breathing exercises in our Wellness section? 🌬️" },
  { keywords: ['stress', 'stressed', 'overwhelmed', 'pressure'],
    reply: "Stress is your body's response to demands — it's normal, but chronic stress needs attention. Some helpful strategies: break tasks into smaller steps, take short breaks, practice mindfulness, and ensure you're getting enough sleep. Our Wellness section has guided meditation that can help. 🧘" },
  { keywords: ['sleep', 'insomnia', 'tired', 'exhausted', 'cant sleep'],
    reply: "Sleep is foundational to mental health. Try maintaining a consistent sleep schedule, avoiding screens 1 hour before bed, keeping your room cool and dark, and trying progressive muscle relaxation. If sleep issues persist, it's worth discussing with a counselor. 🌙" },
  { keywords: ['angry', 'anger', 'frustrated', 'irritated', 'rage'],
    reply: "Anger is a valid emotion, but it's important to express it constructively. When you feel anger rising, try the STOP technique: Stop, Take a breath, Observe your feelings, Proceed mindfully. Physical exercise can also be a great outlet for releasing tension. 💪" },
  { keywords: ['lonely', 'alone', 'isolated', 'no friends'],
    reply: "Loneliness is one of the most painful human experiences. Our Community section is a safe space where you can connect with others who understand what you're going through. You might also consider joining local groups or volunteering — connection often comes from shared purpose. 🤝" },
  { keywords: ['happy', 'good', 'great', 'wonderful', 'amazing'],
    reply: "That's wonderful to hear! 😊 Positive emotions are worth celebrating and nurturing. Consider logging this mood in your Mood Tracker to build awareness of what brings you joy. Gratitude journaling can also help sustain positive feelings." },
  { keywords: ['help', 'support', 'need help', 'crisis'],
    reply: "I'm here for you. If you're in immediate distress, please reach out to a crisis helpline — in India: iCall at 9152987821. For ongoing support, our counselors are available to book appointments. You deserve care and support. 🌿" },
  { keywords: ['meditation', 'meditate', 'mindfulness'],
    reply: "Meditation is one of the most evidence-backed tools for mental wellness. Even 5 minutes a day can reduce anxiety and improve focus. Check out our Wellness section for guided meditation exercises. Start with simple breath awareness — just observe your breath without trying to change it. 🧘‍♀️" },
  { keywords: ['appointment', 'counselor', 'therapist', 'book'],
    reply: "Booking a session with a counselor is a great step! Head to the Appointments section, choose a counselor based on their specialization, and pick a time that works for you. Our counselors are trained mental health professionals ready to support you. 📅" },
];

const DEFAULT_REPLY = "Thank you for sharing that with me. I'm here to listen and support you. Mental health is a journey, and every step you take matters. Would you like to explore our mood tracker, wellness exercises, or speak with a professional counselor? 💚";

// ─── System prompt for OpenAI ─────────────────────────────────────────────
const SYSTEM_PROMPT = `You are AROGYA's compassionate AI mental health support assistant. 
Your role is to:
- Provide empathetic, non-judgmental emotional support
- Suggest evidence-based coping strategies (breathing, mindfulness, CBT techniques)
- Encourage professional help when appropriate
- Never diagnose or prescribe medication
- Keep responses warm, concise (2-4 sentences), and actionable
- If someone expresses suicidal thoughts, immediately provide crisis helpline numbers
- Always remind users that you are an AI and not a replacement for professional therapy`;

const getRuleBasedReply = (message) => {
  const lower = message.toLowerCase();
  for (const item of FALLBACK_RESPONSES) {
    if (item.keywords.some(kw => lower.includes(kw))) return item.reply;
  }
  return DEFAULT_REPLY;
};

const Chatbot = () => {
  const { user } = useAuth();
  const [messages, setMessages] = useState([
    {
      role: 'assistant',
      content: `Hello ${user?.name?.split(' ')[0] || 'there'}! 👋 I'm AROGYA's AI support companion. I'm here to listen, support, and guide you. How are you feeling today?`,
      time: new Date(),
    }
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const bottomRef = useRef(null);

  // Auto-scroll to latest message
  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const sendMessage = async () => {
    const text = input.trim();
    if (!text || loading) return;

    const userMsg = { role: 'user', content: text, time: new Date() };
    setMessages(prev => [...prev, userMsg]);
    setInput('');
    setLoading(true);

    try {
      const apiKey = process.env.REACT_APP_OPENAI_API_KEY;

      if (apiKey) {
        // ── Real OpenAI call ──────────────────────────────────────────────
        const history = messages.map(m => ({ role: m.role, content: m.content }));
        const res = await axios.post(
          'https://api.openai.com/v1/chat/completions',
          {
            model: 'gpt-3.5-turbo',
            messages: [
              { role: 'system', content: SYSTEM_PROMPT },
              ...history,
              { role: 'user', content: text },
            ],
            max_tokens: 300,
            temperature: 0.7,
          },
          { headers: { Authorization: `Bearer ${apiKey}`, 'Content-Type': 'application/json' } }
        );
        const reply = res.data.choices[0].message.content;
        setMessages(prev => [...prev, { role: 'assistant', content: reply, time: new Date() }]);
      } else {
        // ── Rule-based fallback (no API key needed) ───────────────────────
        await new Promise(r => setTimeout(r, 800)); // simulate thinking
        const reply = getRuleBasedReply(text);
        setMessages(prev => [...prev, { role: 'assistant', content: reply, time: new Date() }]);
      }
    } catch (err) {
      const fallback = getRuleBasedReply(text);
      setMessages(prev => [...prev, { role: 'assistant', content: fallback, time: new Date() }]);
    } finally {
      setLoading(false);
    }
  };

  const clearChat = () => {
    setMessages([{
      role: 'assistant',
      content: `Hello again! How can I support you today? 💚`,
      time: new Date(),
    }]);
  };

  const formatTime = (date) =>
    new Date(date).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

  // Quick suggestion chips
  const suggestions = [
    "I'm feeling anxious today",
    "Help me with breathing exercises",
    "I can't sleep well",
    "I feel overwhelmed",
    "I need to talk to someone",
  ];

  return (
    <Layout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h4 className="fw-bold mb-0">AI Support Chat 🤖</h4>
          <p className="text-muted small mb-0">
            A safe space to talk. Not a replacement for professional therapy.
          </p>
        </div>
        <button className="btn btn-outline-secondary btn-sm" onClick={clearChat}>
          <FaTrash className="me-1" /> Clear Chat
        </button>
      </div>

      {/* Chat Window */}
      <div className="arogya-card overflow-hidden" style={{ maxWidth: 760 }}>
        {/* Messages */}
        <div style={{ height: 460, overflowY: 'auto', padding: '20px' }}>
          {messages.map((msg, i) => (
            <div key={i} className={`d-flex gap-2 mb-3 ${msg.role === 'user' ? 'flex-row-reverse' : ''}`}>
              {/* Avatar */}
              <div className="rounded-circle d-flex align-items-center justify-content-center flex-shrink-0"
                   style={{
                     width: 36, height: 36,
                     background: msg.role === 'assistant' ? '#6c63ff22' : '#00b89422',
                     color: msg.role === 'assistant' ? '#6c63ff' : '#00b894',
                   }}>
                {msg.role === 'assistant' ? <FaRobot size={16} /> : <FaUser size={16} />}
              </div>

              {/* Bubble */}
              <div style={{ maxWidth: '75%' }}>
                <div className="rounded-3 px-3 py-2"
                     style={{
                       background: msg.role === 'assistant' ? '#f8f9ff' : 'linear-gradient(135deg, #6c63ff, #a29bfe)',
                       color: msg.role === 'assistant' ? '#2d3436' : 'white',
                       border: msg.role === 'assistant' ? '1px solid #e8e8f0' : 'none',
                       lineHeight: 1.6,
                     }}>
                  {msg.content}
                </div>
                <div className={`text-muted mt-1 ${msg.role === 'user' ? 'text-end' : ''}`}
                     style={{ fontSize: '0.7rem' }}>
                  {formatTime(msg.time)}
                </div>
              </div>
            </div>
          ))}

          {/* Typing indicator */}
          {loading && (
            <div className="d-flex gap-2 mb-3">
              <div className="rounded-circle d-flex align-items-center justify-content-center"
                   style={{ width: 36, height: 36, background: '#6c63ff22', color: '#6c63ff' }}>
                <FaRobot size={16} />
              </div>
              <div className="rounded-3 px-3 py-2 d-flex align-items-center gap-1"
                   style={{ background: '#f8f9ff', border: '1px solid #e8e8f0' }}>
                <span className="spinner-grow spinner-grow-sm" style={{ color: '#6c63ff' }} />
                <span className="spinner-grow spinner-grow-sm" style={{ color: '#6c63ff', animationDelay: '0.15s' }} />
                <span className="spinner-grow spinner-grow-sm" style={{ color: '#6c63ff', animationDelay: '0.3s' }} />
              </div>
            </div>
          )}
          <div ref={bottomRef} />
        </div>

        {/* Suggestion Chips */}
        <div className="px-4 pb-2 d-flex gap-2 flex-wrap border-top pt-3">
          {suggestions.map((s, i) => (
            <button key={i} className="btn btn-sm btn-outline-secondary rounded-pill"
              style={{ fontSize: '0.75rem' }}
              onClick={() => { setInput(s); }}>
              {s}
            </button>
          ))}
        </div>

        {/* Input Area */}
        <div className="p-3 border-top d-flex gap-2">
          <input
            className="form-control"
            placeholder="Type your message... (Press Enter to send)"
            value={input}
            onChange={e => setInput(e.target.value)}
            onKeyDown={e => e.key === 'Enter' && !e.shiftKey && sendMessage()}
            disabled={loading}
          />
          <button className="btn btn-arogya px-3" onClick={sendMessage} disabled={loading || !input.trim()}>
            <FaPaperPlane />
          </button>
        </div>
      </div>

      {/* Disclaimer */}
      <div className="mt-3 p-3 rounded text-muted small"
           style={{ background: '#fff3cd', border: '1px solid #ffc107', maxWidth: 760 }}>
        ⚠️ <strong>Disclaimer:</strong> This AI chatbot provides general mental wellness support only.
        It is not a substitute for professional mental health care. If you are in crisis, please call
        iCall: <strong>9152987821</strong> or Vandrevala Foundation: <strong>1860-2662-345</strong>.
      </div>
    </Layout>
  );
};

export default Chatbot;

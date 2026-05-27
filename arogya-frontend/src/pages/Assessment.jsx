import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { assessmentAPI } from '../services/api';
import { toast } from 'react-toastify';

const QUESTIONS = {
  ANXIETY: [
    'I feel nervous or on edge',
    'I cannot stop or control worrying',
    'I worry too much about different things',
    'I have trouble relaxing',
    'I am so restless that it is hard to sit still',
  ],
  DEPRESSION: [
    'I have little interest or pleasure in doing things',
    'I feel down, depressed, or hopeless',
    'I have trouble falling or staying asleep',
    'I feel tired or have little energy',
    'I feel bad about myself',
  ],
  STRESS: [
    'I feel overwhelmed by my responsibilities',
    'I have difficulty concentrating',
    'I feel irritable or angry easily',
    'I experience physical symptoms like headaches',
    'I feel like I cannot cope with things',
  ],
};

/**
 * Assessment page — mental health self-assessment with scoring.
 */
const Assessment = () => {
  const [testType, setTestType] = useState('ANXIETY');
  const [answers, setAnswers] = useState(Array(5).fill(0));
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [tab, setTab] = useState('test');

  useEffect(() => {
    fetchHistory();
  }, []);

  const fetchHistory = async () => {
    try {
      const res = await assessmentAPI.getHistory();
      setHistory(res.data);
    } catch {}
  };

  const handleAnswer = (index, value) => {
    const updated = [...answers];
    updated[index] = parseInt(value);
    setAnswers(updated);
  };

  const handleSubmit = async () => {
    const score = answers.reduce((a, b) => a + b, 0);
    setLoading(true);
    try {
      const res = await assessmentAPI.submit({ testType, score });
      setResult(res.data);
      toast.success('Assessment submitted!');
      fetchHistory();
    } catch { toast.error('Failed to submit assessment'); }
    finally { setLoading(false); }
  };

  const resultColor = (r) => {
    if (r === 'Normal') return '#00b894';
    if (r === 'Mild Stress') return '#fdcb6e';
    return '#e17055';
  };

  return (
    <Layout>
      <h4 className="fw-bold mb-4">Mental Health Assessment 📋</h4>

      <ul className="nav nav-tabs mb-4">
        {['test', 'history'].map(t => (
          <li key={t} className="nav-item">
            <button className={`nav-link ${tab === t ? 'active' : ''}`} onClick={() => setTab(t)}>
              {t === 'test' ? 'Take Assessment' : 'History'}
            </button>
          </li>
        ))}
      </ul>

      {tab === 'test' && (
        <div className="arogya-card p-4" style={{ maxWidth: 700 }}>
          {/* Test Type Selector */}
          <div className="mb-4">
            <label className="form-label fw-semibold">Select Assessment Type</label>
            <div className="d-flex gap-2">
              {['ANXIETY', 'DEPRESSION', 'STRESS'].map(type => (
                <button key={type} type="button"
                  className={`btn ${testType === type ? 'btn-arogya' : 'btn-outline-secondary'}`}
                  onClick={() => { setTestType(type); setAnswers(Array(5).fill(0)); setResult(null); }}>
                  {type}
                </button>
              ))}
            </div>
          </div>

          {/* Questions */}
          <p className="text-muted mb-3">Rate each statement: 0 = Not at all, 1 = Several days, 2 = More than half, 3 = Nearly every day</p>
          {QUESTIONS[testType].map((q, i) => (
            <div key={i} className="mb-4">
              <label className="form-label fw-semibold">{i + 1}. {q}</label>
              <div className="d-flex gap-3">
                {[0, 1, 2, 3].map(val => (
                  <label key={val} className="d-flex align-items-center gap-1 cursor-pointer">
                    <input type="radio" name={`q${i}`} value={val}
                      checked={answers[i] === val}
                      onChange={() => handleAnswer(i, val)} />
                    <span>{val}</span>
                  </label>
                ))}
              </div>
            </div>
          ))}

          <div className="d-flex align-items-center justify-content-between mt-2">
            <div className="fw-semibold">Total Score: {answers.reduce((a, b) => a + b, 0)}/15</div>
            <button className="btn btn-arogya" onClick={handleSubmit} disabled={loading}>
              {loading ? <span className="spinner-border spinner-border-sm me-2" /> : null}
              Submit Assessment
            </button>
          </div>

          {/* Result */}
          {result && (
            <div className="mt-4 p-4 rounded text-center"
                 style={{ background: resultColor(result.result) + '22', border: `2px solid ${resultColor(result.result)}` }}>
              <h5 className="fw-bold" style={{ color: resultColor(result.result) }}>
                Result: {result.result}
              </h5>
              <p className="mb-0">Score: {result.score}/15 | Test: {result.testType}</p>
              {result.result === 'High Stress' && (
                <p className="mt-2 text-danger fw-semibold">
                  ⚠️ We recommend speaking with a counselor. Please book an appointment.
                </p>
              )}
            </div>
          )}
        </div>
      )}

      {tab === 'history' && (
        <div>
          {history.length === 0 ? (
            <div className="arogya-card p-4 text-center text-muted">No assessments taken yet.</div>
          ) : (
            history.map(a => (
              <div key={a.id} className="arogya-card p-3 mb-3 d-flex align-items-center justify-content-between">
                <div>
                  <span className="badge-arogya me-2">{a.testType}</span>
                  <span className="fw-semibold">{a.result}</span>
                  <div className="text-muted small mt-1">Score: {a.score}/15 | {new Date(a.submittedAt).toLocaleDateString()}</div>
                </div>
                <div className="fw-bold fs-4" style={{ color: resultColor(a.result) }}>{a.score}</div>
              </div>
            ))
          )}
        </div>
      )}
    </Layout>
  );
};

export default Assessment;

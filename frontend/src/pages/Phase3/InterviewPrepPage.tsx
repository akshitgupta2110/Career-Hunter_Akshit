import { useState } from 'react';
import axios from 'axios';
import toast from 'react-hot-toast';
import '../../styles/Phase3.css';

interface Phase3Props {
  profileId: number | null;
  onSetProfileId: (id: number) => void;
}

interface InterviewQuestion {
  question: string;
  evaluationCriteria: string;
  category: string;
}

export default function InterviewPrepPage({ profileId }: Phase3Props) {
  const [roleTitle, setRoleTitle] = useState('');
  const [roleLevel, setRoleLevel] = useState('Mid');
  const [questions, setQuestions] = useState<InterviewQuestion[]>([]);
  const [currentQuestionIdx, setCurrentQuestionIdx] = useState(0);
  const [response, setResponse] = useState('');
  const [feedback, setFeedback] = useState('');
  const [scores, setScores] = useState<any>(null);
  const [loading, setLoading] = useState(false);

  const API_URL = 'http://localhost:8080/api/v1';

  const handleGenerateQuestions = async () => {
    if (!roleTitle) {
      toast.error('Please enter a role title');
      return;
    }

    setLoading(true);
    try {
      const response = await axios.get(
        `${API_URL}/insights/interview-prep/questions?roleTitle=${roleTitle}&roleLevel=${roleLevel}`
      );
      setQuestions(response.data.questions);
      setCurrentQuestionIdx(0);
      toast.success('Questions generated!');
    } catch (error) {
      toast.error('Failed to generate questions');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmitResponse = async () => {
    if (!profileId || !response.trim()) {
      toast.error('Please provide a response');
      return;
    }

    setLoading(true);
    try {
      const result = await axios.post(`${API_URL}/insights/interview-prep/record`, {
        profileId,
        roleTitle,
        response,
        attemptNumber: 1,
      });

      setFeedback(result.data.feedback);
      setScores(result.data.scores);
      toast.success('Response recorded!');
    } catch (error) {
      toast.error('Failed to record response');
    } finally {
      setLoading(false);
    }
  };

  const handleNextQuestion = () => {
    if (currentQuestionIdx < questions.length - 1) {
      setCurrentQuestionIdx(currentQuestionIdx + 1);
      setResponse('');
      setFeedback('');
      setScores(null);
    }
  };

  if (!questions.length) {
    return (
      <div className="phase3-container">
        <h2>Phase 3: Interview Preparation</h2>
        <div className="card">
          <h3>Practice Interview Questions</h3>
          <p>Get role-specific interview questions and AI-driven feedback.</p>

          <div className="input-group">
            <label>Role Title</label>
            <input
              type="text"
              value={roleTitle}
              onChange={(e) => setRoleTitle(e.target.value)}
              placeholder="e.g., Senior Manager BTL Marketing"
            />
          </div>

          <div className="input-group">
            <label>Role Level</label>
            <select value={roleLevel} onChange={(e) => setRoleLevel(e.target.value)}>
              <option>Junior</option>
              <option>Mid</option>
              <option>Senior</option>
              <option>Lead</option>
              <option>Executive</option>
            </select>
          </div>

          <button
            className="button"
            onClick={handleGenerateQuestions}
            disabled={loading}
          >
            {loading ? 'Generating...' : 'Generate Interview Questions'}
          </button>
        </div>
      </div>
    );
  }

  const currentQuestion = questions[currentQuestionIdx];

  return (
    <div className="phase3-container">
      <h2>Phase 3: Interview Preparation</h2>

      <div className="card interview-panel">
        <div className="progress">
          Question {currentQuestionIdx + 1} of {questions.length}
        </div>

        <div className="question-card">
          <h4>{currentQuestion.question}</h4>
          <p className="criteria">
            <strong>Evaluation Criteria:</strong> {currentQuestion.evaluationCriteria}
          </p>
        </div>

        <div className="input-group">
          <label>Your Answer (Speak or type your response)</label>
          <textarea
            value={response}
            onChange={(e) => setResponse(e.target.value)}
            placeholder="Share your response here... Use STAR method if applicable (Situation, Task, Action, Result)"
            rows={8}
          />
        </div>

        <button
          className="button"
          onClick={handleSubmitResponse}
          disabled={loading || !response.trim()}
        >
          {loading ? 'Analyzing...' : 'Submit & Get Feedback'}
        </button>

        {feedback && (
          <div className="feedback-section">
            <h4>AI Feedback</h4>
            <pre>{feedback}</pre>

            {scores && (
              <div className="scores-breakdown">
                <h5>Scores:</h5>
                <div className="score-item">
                  <span>Content:</span>
                  <div className="score-bar">
                    <div
                      className="score-fill"
                      style={{ width: `${scores.content}%` }}
                    />
                  </div>
                  <span>{scores.content}/100</span>
                </div>
                <div className="score-item">
                  <span>Delivery:</span>
                  <div className="score-bar">
                    <div
                      className="score-fill"
                      style={{ width: `${scores.delivery}%` }}
                    />
                  </div>
                  <span>{scores.delivery}/100</span>
                </div>
                <div className="score-item">
                  <span>Confidence:</span>
                  <div className="score-bar">
                    <div
                      className="score-fill"
                      style={{ width: `${scores.confidence}%` }}
                    />
                  </div>
                  <span>{scores.confidence}/100</span>
                </div>
              </div>
            )}

            {currentQuestionIdx < questions.length - 1 && (
              <button className="button secondary" onClick={handleNextQuestion}>
                Next Question →
              </button>
            )}

            {currentQuestionIdx === questions.length - 1 && (
              <button
                className="button secondary"
                onClick={() => {
                  setQuestions([]);
                  setCurrentQuestionIdx(0);
                  setResponse('');
                  setFeedback('');
                }}
              >
                Start New Interview Practice
              </button>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

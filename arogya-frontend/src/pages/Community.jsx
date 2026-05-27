import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { communityAPI } from '../services/api';
import { toast } from 'react-toastify';
import { FaHeart, FaFlag, FaComment, FaPaperPlane } from 'react-icons/fa';

/**
 * Community page — anonymous support forum.
 */
const Community = () => {
  const [posts, setPosts] = useState([]);
  const [form, setForm] = useState({ title: '', content: '', anonymousName: '' });
  const [commentForms, setCommentForms] = useState({});
  const [loading, setLoading] = useState(false);
  const [tab, setTab] = useState('feed');
  const [expandedPost, setExpandedPost] = useState(null);

  useEffect(() => { fetchPosts(); }, []);

  const fetchPosts = async () => {
    try {
      const res = await communityAPI.getAllPosts();
      setPosts(res.data);
    } catch {}
  };

  const handlePost = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await communityAPI.createPost(form);
      toast.success('Post shared with the community! 💚');
      setForm({ title: '', content: '', anonymousName: '' });
      fetchPosts();
      setTab('feed');
    } catch { toast.error('Failed to create post'); }
    finally { setLoading(false); }
  };

  const handleLike = async (id) => {
    try {
      const res = await communityAPI.likePost(id);
      setPosts(posts.map(p => p.id === id ? res.data : p));
    } catch {}
  };

  const handleReport = async (id) => {
    if (!window.confirm('Report this post for inappropriate content?')) return;
    try {
      await communityAPI.reportPost(id);
      toast.info('Post reported. Our team will review it.');
    } catch {}
  };

  const handleComment = async (postId) => {
    const content = commentForms[postId];
    if (!content?.trim()) return;
    try {
      await communityAPI.addComment({ postId, content });
      setCommentForms({ ...commentForms, [postId]: '' });
      fetchPosts();
    } catch { toast.error('Failed to add comment'); }
  };

  return (
    <Layout>
      <h4 className="fw-bold mb-4">Community Support 💬</h4>
      <p className="text-muted mb-4">A safe, anonymous space to share your thoughts and support others.</p>

      <ul className="nav nav-tabs mb-4">
        <li className="nav-item">
          <button className={`nav-link ${tab === 'feed' ? 'active' : ''}`} onClick={() => setTab('feed')}>
            Community Feed ({posts.length})
          </button>
        </li>
        <li className="nav-item">
          <button className={`nav-link ${tab === 'new' ? 'active' : ''}`} onClick={() => setTab('new')}>
            Share Your Story
          </button>
        </li>
      </ul>

      {/* New Post Form */}
      {tab === 'new' && (
        <div className="arogya-card p-4" style={{ maxWidth: 700 }}>
          <h6 className="fw-semibold mb-3">Share with the Community</h6>
          <form onSubmit={handlePost}>
            <div className="mb-3">
              <label className="form-label fw-semibold">Display Name (optional)</label>
              <input className="form-control" placeholder="Leave blank to post anonymously"
                value={form.anonymousName} onChange={e => setForm({ ...form, anonymousName: e.target.value })} />
            </div>
            <div className="mb-3">
              <label className="form-label fw-semibold">Title</label>
              <input className="form-control" placeholder="What's on your mind?" required
                value={form.title} onChange={e => setForm({ ...form, title: e.target.value })} />
            </div>
            <div className="mb-4">
              <label className="form-label fw-semibold">Your Story</label>
              <textarea className="form-control" rows={5} required
                placeholder="Share your experience, feelings, or ask for support..."
                value={form.content} onChange={e => setForm({ ...form, content: e.target.value })} />
            </div>
            <button type="submit" className="btn btn-arogya" disabled={loading}>
              {loading ? <span className="spinner-border spinner-border-sm me-2" /> : <FaPaperPlane className="me-2" />}
              Share Post
            </button>
          </form>
        </div>
      )}

      {/* Feed */}
      {tab === 'feed' && (
        <div>
          {posts.length === 0 ? (
            <div className="arogya-card p-4 text-center text-muted">
              No posts yet. Be the first to share!
            </div>
          ) : (
            posts.map(post => (
              <div key={post.id} className="arogya-card p-4 mb-4">
                {/* Post Header */}
                <div className="d-flex justify-content-between align-items-start mb-2">
                  <div>
                    <h6 className="fw-bold mb-0">{post.title}</h6>
                    <small className="text-muted">
                      by {post.authorName} · {new Date(post.createdAt).toLocaleDateString()}
                    </small>
                  </div>
                </div>

                {/* Content */}
                <p className="mb-3">{post.content}</p>

                {/* Actions */}
                <div className="d-flex gap-3 align-items-center">
                  <button className="btn btn-sm btn-outline-danger d-flex align-items-center gap-1"
                    onClick={() => handleLike(post.id)}>
                    <FaHeart /> {post.likesCount}
                  </button>
                  <button className="btn btn-sm btn-outline-secondary d-flex align-items-center gap-1"
                    onClick={() => setExpandedPost(expandedPost === post.id ? null : post.id)}>
                    <FaComment /> {post.comments?.length || 0}
                  </button>
                  <button className="btn btn-sm btn-outline-warning d-flex align-items-center gap-1"
                    onClick={() => handleReport(post.id)}>
                    <FaFlag />
                  </button>
                </div>

                {/* Comments Section */}
                {expandedPost === post.id && (
                  <div className="mt-3 pt-3 border-top">
                    {post.comments?.map(c => (
                      <div key={c.id} className="d-flex gap-2 mb-2">
                        <div className="rounded-circle bg-primary d-flex align-items-center justify-content-center text-white"
                             style={{ width: 32, height: 32, minWidth: 32, fontSize: '0.75rem' }}>
                          {c.userName?.charAt(0)}
                        </div>
                        <div className="bg-light rounded p-2 flex-grow-1">
                          <div className="fw-semibold small">{c.userName}</div>
                          <div className="small">{c.content}</div>
                        </div>
                      </div>
                    ))}

                    {/* Add Comment */}
                    <div className="d-flex gap-2 mt-2">
                      <input className="form-control form-control-sm"
                        placeholder="Write a supportive comment..."
                        value={commentForms[post.id] || ''}
                        onChange={e => setCommentForms({ ...commentForms, [post.id]: e.target.value })}
                        onKeyDown={e => e.key === 'Enter' && handleComment(post.id)} />
                      <button className="btn btn-arogya btn-sm" onClick={() => handleComment(post.id)}>
                        <FaPaperPlane />
                      </button>
                    </div>
                  </div>
                )}
              </div>
            ))
          )}
        </div>
      )}
    </Layout>
  );
};

export default Community;

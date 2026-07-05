import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { bookmarkApi } from '../api/bookmarkApi';
import type { Bookmark } from '../types';
import JobCard from '../components/jobs/JobCard';
import { HiOutlineBookmark, HiOutlineTrash, HiOutlineInbox } from 'react-icons/hi';
import toast from 'react-hot-toast';
import './BookmarksPage.css';

export default function BookmarksPage() {
  const [bookmarks, setBookmarks] = useState<Bookmark[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [activeCollection, setActiveCollection] = useState('All');

  const fetchBookmarks = async () => {
    try {
      setIsLoading(true);
      const data = await bookmarkApi.getBookmarks(page, 12);
      setBookmarks(data.content);
      setTotalPages(data.totalPages);
    } catch (error) {
      toast.error('Failed to load bookmarks');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchBookmarks();
  }, [page]);

  const handleRemoveBookmark = async (bookmarkId: number) => {
    try {
      await bookmarkApi.deleteBookmark(bookmarkId);
      toast.success('Job removed from bookmarks');
      // Refresh list
      fetchBookmarks();
    } catch (error) {
      toast.error('Failed to remove bookmark');
    }
  };

  // Get unique collection names for filtering
  const collections = ['All', ...Array.from(new Set(bookmarks.map((b) => b.collectionName)))];

  const filteredBookmarks = activeCollection === 'All'
    ? bookmarks
    : bookmarks.filter((b) => b.collectionName === activeCollection);

  return (
    <div className="page-wrapper bookmarks-page">
      <div className="glow-orb glow-orb-1"></div>
      <div className="glow-orb glow-orb-2"></div>

      <div className="page-content container">
        <div className="page-header">
          <h1 className="page-title">Saved Jobs</h1>
          <p className="page-subtitle">
            Keep track of interesting job listings and application opportunities you've bookmarked.
          </p>
        </div>

        {/* Collection Tabs */}
        {bookmarks.length > 0 && collections.length > 2 && (
          <div className="collection-tabs glass-card">
            {collections.map((col) => (
              <button
                key={col}
                className={`tab-btn ${activeCollection === col ? 'active' : ''}`}
                onClick={() => setActiveCollection(col)}
              >
                {col}
              </button>
            ))}
          </div>
        )}

        {/* Main Content List */}
        {isLoading ? (
          <div className="bookmarks-loading">
            <div className="spinner" />
          </div>
        ) : bookmarks.length === 0 ? (
          <div className="empty-state glass-card">
            <div className="empty-state-icon">
              <HiOutlineBookmark />
            </div>
            <h3 className="empty-state-title">No Saved Jobs Yet</h3>
            <p className="empty-state-text">
              When you find jobs that interest you, click the bookmark icon to save them here for later.
            </p>
            <Link to="/jobs" className="btn btn-primary">
              Explore Jobs
            </Link>
          </div>
        ) : filteredBookmarks.length === 0 ? (
          <div className="empty-state glass-card">
            <div className="empty-state-icon">
              <HiOutlineInbox />
            </div>
            <h3 className="empty-state-title">Collection Empty</h3>
            <p className="empty-state-text">
              No bookmarks in the "{activeCollection}" collection.
            </p>
          </div>
        ) : (
          <>
            <div className="bookmarks-list">
              {filteredBookmarks.map((bookmark) => (
                <div key={bookmark.id} className="bookmark-card-wrapper glass-card hover-glow">
                  {/* Job card representation */}
                  <div className="bookmark-job-details">
                    <JobCard job={bookmark.job} />
                  </div>
                  
                  {/* Bookmark specific actions */}
                  <div className="bookmark-actions">
                    <span className="bookmark-collection-badge">
                      Collection: {bookmark.collectionName}
                    </span>
                    <button
                      onClick={() => handleRemoveBookmark(bookmark.id)}
                      className="btn btn-danger-text remove-bookmark-btn"
                      title="Remove Bookmark"
                    >
                      <HiOutlineTrash /> Remove
                    </button>
                  </div>
                </div>
              ))}
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="pagination-container">
                <button
                  disabled={page === 0}
                  onClick={() => setPage(page - 1)}
                  className="btn btn-secondary btn-pagination"
                >
                  Prev
                </button>
                <span className="pagination-info">
                  Page {page + 1} of {totalPages}
                </span>
                <button
                  disabled={page === totalPages - 1}
                  onClick={() => setPage(page + 1)}
                  className="btn btn-secondary btn-pagination"
                >
                  Next
                </button>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}

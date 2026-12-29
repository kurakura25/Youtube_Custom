import React, { useState } from 'react';
import {
  ChevronDown,
  ChevronUp,
  Heart,
  MessageCircle,
  Play,
  Search,
  Send,
  Share2,
  X,
} from 'lucide-react';
import { Channel, CommentItem, Video } from '../types';
import { formatCompactCount, formatViews, getInitials } from '../utils/formatters';
import { SheetShell } from './Overlays';

interface ShortsViewProps {
  shorts: Video[];
  searchQuery: string;
  onSearchChange: (q: string) => void;
  likedIds: string[];
  subscribedIds: string[];
  getChannel: (id: string) => Channel | undefined;
  getComments: (videoId: string) => CommentItem[];
  onToggleLike: (videoId: string) => void;
  onToggleSubscribe: (channelId: string) => void;
  onAddComment: (videoId: string, text: string) => boolean;
  onShare: (video: Video) => void;
}

export function ShortsView({
  shorts,
  searchQuery,
  onSearchChange,
  likedIds,
  subscribedIds,
  getChannel,
  getComments,
  onToggleLike,
  onToggleSubscribe,
  onAddComment,
  onShare,
}: ShortsViewProps) {
  const [activeIndex, setActiveIndex] = useState(0);
  const [showSearch, setShowSearch] = useState(false);
  const [commentVideo, setCommentVideo] = useState<Video | null>(null);
  const [draft, setDraft] = useState('');

  const safeIndex = Math.min(activeIndex, Math.max(0, shorts.length - 1));
  const current = shorts[safeIndex];

  const handleStep = (delta: number) => {
    setActiveIndex((idx) => {
      const next = idx + delta;
      if (next < 0) return 0;
      if (next >= shorts.length) return shorts.length - 1;
      return next;
    });
  };

  const handleCommentSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!commentVideo) return;
    if (onAddComment(commentVideo.id, draft)) {
      setDraft('');
    }
  };

  return (
    <div className="flex min-h-[calc(100vh-120px)] flex-col items-center justify-center px-3 py-4 lg:min-h-[calc(100vh-88px)] lg:px-6">
      {/* Top Shorts Bar */}
      <div className="mb-3 flex w-full max-w-[420px] items-center justify-between gap-2">
        {showSearch ? (
          <div className="flex flex-1 items-center gap-2 rounded-xl border border-zinc-200 bg-zinc-100 px-3 py-1.5 dark:border-zinc-700 dark:bg-[#1A1A1F]">
            <Search className="h-4 w-4 text-zinc-500" />
            <input
              type="text"
              autoFocus
              value={searchQuery}
              onChange={(e) => {
                onSearchChange(e.target.value);
                setActiveIndex(0);
              }}
              placeholder="Tìm kiếm Shorts..."
              className="min-w-0 flex-1 bg-transparent text-sm outline-none"
            />
            <button
              type="button"
              onClick={() => {
                onSearchChange('');
                setShowSearch(false);
              }}
              aria-label="Đóng tìm kiếm Shorts"
              className="p-1 text-zinc-500 hover:text-zinc-900 dark:hover:text-white"
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        ) : (
          <>
            <div>
              <h1 className="font-display text-xl font-bold">Shorts</h1>
              <p className="text-xs text-zinc-500 dark:text-zinc-400 tabular-nums">
                {shorts.length > 0 ? `${safeIndex + 1} / ${shorts.length}` : '0 video'}
              </p>
            </div>
            <button
              type="button"
              onClick={() => setShowSearch(true)}
              aria-label="Tìm kiếm Shorts"
              className="flex h-10 w-10 items-center justify-center rounded-full bg-zinc-100 text-zinc-800 transition-colors hover:bg-zinc-200 dark:bg-[#1A1A1F] dark:text-zinc-200 dark:hover:bg-zinc-800"
            >
              <Search className="h-4 w-4" />
            </button>
          </>
        )}
      </div>

      {!current ? (
        <div className="flex w-full max-w-[420px] flex-col items-center rounded-3xl border border-zinc-200 bg-zinc-50 px-6 py-16 text-center dark:border-zinc-800 dark:bg-[#1A1A1F]">
          <Play className="mb-3 h-10 w-10 text-zinc-400" />
          <p className="font-semibold">Không tìm thấy Shorts phù hợp</p>
          <p className="mt-1 text-sm text-zinc-500 dark:text-zinc-400">
            Hãy xóa từ khóa tìm kiếm để xem toàn bộ video ngắn.
          </p>
          <button
            type="button"
            onClick={() => onSearchChange('')}
            className="mt-4 rounded-xl bg-[#E52D27] px-4 py-2 text-sm font-semibold text-white"
          >
            Xem tất cả Shorts
          </button>
        </div>
      ) : (
        <div className="flex items-center gap-4">
          {/* Vertical 9:16 Stage */}
          <div
            className="relative aspect-[9/16] w-[min(92vw,390px)] overflow-hidden rounded-3xl bg-black shadow-2xl"
            style={{
              background: `linear-gradient(160deg, ${current.accentFrom}, ${current.accentTo})`,
            }}
          >
            {current.thumbnail && (
              <img
                src={current.thumbnail}
                alt={current.title}
                referrerPolicy="no-referrer"
                className="absolute inset-0 h-full w-full object-cover opacity-80"
              />
            )}
            <div className="absolute inset-0 bg-gradient-to-b from-black/25 via-transparent to-black/88" />

            {/* Subtle Center Play Indicator */}
            <div className="pointer-events-none absolute left-1/2 top-1/2 flex h-16 w-16 -translate-x-1/2 -translate-y-1/2 items-center justify-center rounded-full bg-white/15 backdrop-blur-sm">
              <Play className="h-7 w-7 translate-x-0.5 fill-white text-white" />
            </div>

            {/* Right Action Rail */}
            <div className="absolute bottom-8 right-3 flex flex-col items-center gap-4">
              {(() => {
                const isLiked = likedIds.includes(current.id);
                const commentCount = getComments(current.id).length;
                return (
                  <>
                    <button
                      type="button"
                      onClick={() => onToggleLike(current.id)}
                      className="flex flex-col items-center gap-1"
                    >
                      <span className="flex h-11 w-11 items-center justify-center rounded-full bg-black/45 backdrop-blur-sm transition-transform active:scale-90">
                        <Heart
                          className={`h-5 w-5 ${
                            isLiked ? 'fill-[#E52D27] text-[#E52D27]' : 'text-white'
                          }`}
                        />
                      </span>
                      <span className="text-[11px] font-medium tabular-nums text-white">
                        {formatCompactCount(
                          current.likeCount + (isLiked ? 1 : 0),
                        )}
                      </span>
                    </button>

                    <button
                      type="button"
                      onClick={() => setCommentVideo(current)}
                      className="flex flex-col items-center gap-1"
                    >
                      <span className="flex h-11 w-11 items-center justify-center rounded-full bg-black/45 backdrop-blur-sm transition-transform active:scale-90">
                        <MessageCircle className="h-5 w-5 text-white" />
                      </span>
                      <span className="text-[11px] font-medium tabular-nums text-white">
                        {commentCount}
                      </span>
                    </button>

                    <button
                      type="button"
                      onClick={() => onShare(current)}
                      className="flex flex-col items-center gap-1"
                    >
                      <span className="flex h-11 w-11 items-center justify-center rounded-full bg-black/45 backdrop-blur-sm transition-transform active:scale-90">
                        <Share2 className="h-5 w-5 text-white" />
                      </span>
                      <span className="text-[11px] font-medium text-white">
                        Chia sẻ
                      </span>
                    </button>
                  </>
                );
              })()}
            </div>

            {/* Bottom Creator & Title Info */}
            <div className="absolute inset-x-0 bottom-0 max-w-[80%] p-4 text-white">
              {(() => {
                const ch = getChannel(current.channelId);
                if (!ch) return null;
                const isSub = subscribedIds.includes(ch.id);
                return (
                  <div className="mb-2.5 flex items-center gap-2.5">
                    <div
                      className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full text-xs font-bold text-white"
                      style={{ backgroundColor: ch.color }}
                    >
                      {getInitials(ch.name)}
                    </div>
                    <span className="truncate text-sm font-semibold">{ch.name}</span>
                    <button
                      type="button"
                      onClick={() => onToggleSubscribe(ch.id)}
                      className={`shrink-0 whitespace-nowrap rounded-lg px-2.5 py-1 text-xs font-semibold transition-colors ${
                        isSub
                          ? 'bg-white/25 text-white hover:bg-white/35'
                          : 'bg-[#E52D27] text-white hover:bg-[#C8201B]'
                      }`}
                    >
                      {isSub ? 'Đã đăng ký' : 'Đăng ký'}
                    </button>
                  </div>
                );
              })()}
              <h2 className="line-clamp-2 font-display text-sm font-semibold leading-snug">
                {current.title}
              </h2>
              <p className="mt-1 text-xs text-white/75">
                {current.category} · {formatViews(current.views)}
              </p>
            </div>
          </div>

          {/* Desktop / Touch Prev-Next Stepper */}
          <div className="hidden flex-col gap-2 sm:flex">
            <button
              type="button"
              onClick={() => handleStep(-1)}
              disabled={safeIndex === 0}
              aria-label="Shorts trước"
              className="flex h-11 w-11 items-center justify-center rounded-full bg-zinc-100 text-zinc-800 transition-colors hover:bg-zinc-200 disabled:opacity-35 dark:bg-[#1A1A1F] dark:text-zinc-200 dark:hover:bg-zinc-800"
            >
              <ChevronUp className="h-5 w-5" />
            </button>
            <button
              type="button"
              onClick={() => handleStep(1)}
              disabled={safeIndex >= shorts.length - 1}
              aria-label="Shorts tiếp theo"
              className="flex h-11 w-11 items-center justify-center rounded-full bg-zinc-100 text-zinc-800 transition-colors hover:bg-zinc-200 disabled:opacity-35 dark:bg-[#1A1A1F] dark:text-zinc-200 dark:hover:bg-zinc-800"
            >
              <ChevronDown className="h-5 w-5" />
            </button>
          </div>
        </div>
      )}

      {/* Mobile Prev/Next Strip */}
      {shorts.length > 1 && (
        <div className="mt-3 flex items-center gap-3 sm:hidden">
          <button
            type="button"
            onClick={() => handleStep(-1)}
            disabled={safeIndex === 0}
            className="flex min-h-[40px] items-center gap-1 rounded-xl bg-zinc-100 px-4 text-sm font-medium disabled:opacity-35 dark:bg-[#1A1A1F]"
          >
            <ChevronUp className="h-4 w-4" /> Trước
          </button>
          <button
            type="button"
            onClick={() => handleStep(1)}
            disabled={safeIndex >= shorts.length - 1}
            className="flex min-h-[40px] items-center gap-1 rounded-xl bg-zinc-100 px-4 text-sm font-medium disabled:opacity-35 dark:bg-[#1A1A1F]"
          >
            Tiếp <ChevronDown className="h-4 w-4" />
          </button>
        </div>
      )}

      {/* Shorts Comments Sheet */}
      {commentVideo && (
        <SheetShell
          title={`Bình luận (${getComments(commentVideo.id).length})`}
          onClose={() => setCommentVideo(null)}
        >
          <div className="space-y-4 p-5">
            <div className="max-h-60 space-y-3 overflow-y-auto">
              {getComments(commentVideo.id).length === 0 ? (
                <p className="py-6 text-center text-sm text-zinc-500">
                  Chưa có bình luận nào. Hãy chia sẻ cảm nghĩ của bạn!
                </p>
              ) : (
                getComments(commentVideo.id).map((c) => (
                  <div key={c.id} className="border-b border-zinc-200 pb-2.5 dark:border-zinc-800">
                    <p className="text-xs text-zinc-500 dark:text-zinc-400">
                      <span className="font-semibold text-[#0F0F10] dark:text-[#F5F5F7]">
                        {c.username}
                      </span>
                      {' · '}
                      {c.createdAt}
                    </p>
                    <p className="mt-1 text-sm">{c.content}</p>
                  </div>
                ))
              )}
            </div>
            <form onSubmit={handleCommentSubmit} className="flex gap-2">
              <input
                type="text"
                value={draft}
                onChange={(e) => setDraft(e.target.value)}
                placeholder="Thêm bình luận..."
                className="min-w-0 flex-1 rounded-xl border border-zinc-200 bg-white px-3.5 py-2.5 text-sm outline-none focus:border-[#E52D27] dark:border-zinc-700 dark:bg-zinc-900"
              />
              <button
                type="submit"
                aria-label="Gửi bình luận"
                className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-[#E52D27] text-white hover:bg-[#C8201B]"
              >
                <Send className="h-4 w-4" />
              </button>
            </form>
          </div>
        </SheetShell>
      )}
    </div>
  );
}

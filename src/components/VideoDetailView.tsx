import React, { useEffect, useState } from 'react';
import {
  ArrowLeft,
  Bookmark,
  Heart,
  Pause,
  Play,
  RotateCcw,
  Send,
  Share2,
  ThumbsDown,
  ThumbsUp,
  Volume2,
  VolumeX,
} from 'lucide-react';
import { Channel, CommentItem, Video } from '../types';
import {
  formatCompactCount,
  formatSeconds,
  formatSubscribers,
  formatViews,
  getInitials,
} from '../utils/formatters';
import { VideoThumbnail } from './VideoThumbnail';

interface VideoDetailViewProps {
  video: Video;
  channel?: Channel;
  recommended: Video[];
  comments: CommentItem[];
  isLiked: boolean;
  isDisliked: boolean;
  isSaved: boolean;
  isFavorite: boolean;
  isSubscribed: boolean;
  effectiveLikeCount: number;
  effectiveSubscriberCount: number;
  getChannel: (id: string) => Channel | undefined;
  onBack: () => void;
  onSelectVideo: (videoId: string) => void;
  onToggleLike: () => void;
  onToggleDislike: () => void;
  onToggleSave: () => void;
  onToggleFavorite: () => void;
  onToggleSubscribe: () => void;
  onShare: () => void;
  onAddComment: (text: string) => boolean;
}

export function VideoDetailView({
  video,
  channel,
  recommended,
  comments,
  isLiked,
  isDisliked,
  isSaved,
  isFavorite,
  isSubscribed,
  effectiveLikeCount,
  effectiveSubscriberCount,
  getChannel,
  onBack,
  onSelectVideo,
  onToggleLike,
  onToggleDislike,
  onToggleSave,
  onToggleFavorite,
  onToggleSubscribe,
  onShare,
  onAddComment,
}: VideoDetailViewProps) {
  const [isPlaying, setIsPlaying] = useState(true);
  const [isMuted, setIsMuted] = useState(false);
  const [elapsed, setElapsed] = useState(0);
  const [descExpanded, setDescExpanded] = useState(false);
  const [draft, setDraft] = useState('');

  useEffect(() => {
    setElapsed(0);
    setIsPlaying(true);
    setDescExpanded(false);
  }, [video.id]);

  useEffect(() => {
    if (!isPlaying) return;
    const id = window.setInterval(() => {
      setElapsed((prev) => {
        if (prev + 1 >= video.durationSeconds) {
          setIsPlaying(false);
          return video.durationSeconds;
        }
        return prev + 1;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [isPlaying, video.durationSeconds]);

  const progress = Math.min(
    100,
    (elapsed / Math.max(1, video.durationSeconds)) * 100,
  );
  const finished = elapsed >= video.durationSeconds;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (onAddComment(draft)) {
      setDraft('');
    }
  };

  return (
    <div className="mx-auto w-full max-w-[1400px] px-0 pb-12 lg:px-6 lg:pt-4">
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-[minmax(0,1fr)_380px]">
        {/* Primary Player + Details + Comments Column */}
        <div className="min-w-0">
          {/* Interactive Simulated Player */}
          <div className="relative aspect-video w-full overflow-hidden bg-black lg:rounded-2xl">
            <VideoThumbnail
              video={video}
              showDuration={false}
              className="h-full w-full"
            />
            <div className="absolute inset-0 bg-gradient-to-b from-black/55 via-black/20 to-black/80" />

            {/* Top bar */}
            <div className="absolute inset-x-0 top-0 flex items-center justify-between p-3 sm:p-4">
              <button
                type="button"
                onClick={onBack}
                aria-label="Quay lại"
                className="flex h-10 w-10 items-center justify-center rounded-full bg-black/45 text-white backdrop-blur-sm transition-colors hover:bg-black/70"
              >
                <ArrowLeft className="h-5 w-5" />
              </button>
              <span className="text-xs font-medium text-white/90">
                {isPlaying ? 'Đang phát mô phỏng' : 'Đã tạm dừng'}
              </span>
            </div>

            {/* Center Play/Pause */}
            <button
              type="button"
              onClick={() => {
                if (finished) {
                  setElapsed(0);
                  setIsPlaying(true);
                } else {
                  setIsPlaying((p) => !p);
                }
              }}
              aria-label={finished ? 'Phát lại' : isPlaying ? 'Tạm dừng' : 'Phát'}
              className="absolute left-1/2 top-1/2 flex h-14 w-14 -translate-x-1/2 -translate-y-1/2 items-center justify-center rounded-full bg-black/60 text-white backdrop-blur-sm transition-transform hover:scale-105 active:scale-95"
            >
              {finished ? (
                <RotateCcw className="h-6 w-6" />
              ) : isPlaying ? (
                <Pause className="h-6 w-6 fill-white" />
              ) : (
                <Play className="h-6 w-6 translate-x-0.5 fill-white" />
              )}
            </button>

            {/* Bottom controls */}
            <div className="absolute inset-x-0 bottom-0 space-y-2 p-3 sm:p-4">
              <input
                type="range"
                min={0}
                max={video.durationSeconds}
                value={elapsed}
                onChange={(e) => setElapsed(Number(e.target.value))}
                aria-label="Thanh tiến trình video"
                className="h-1.5 w-full cursor-pointer appearance-none rounded-full bg-white/30 accent-[#E52D27]"
                style={{
                  background: `linear-gradient(to right, #E52D27 ${progress}%, rgba(255,255,255,0.3) ${progress}%)`,
                }}
              />
              <div className="flex items-center justify-between text-xs text-white">
                <div className="flex items-center gap-3">
                  <button
                    type="button"
                    onClick={() => setIsPlaying((p) => !p)}
                    aria-label={isPlaying ? 'Tạm dừng' : 'Phát'}
                    className="flex h-8 w-8 items-center justify-center rounded-full hover:bg-white/15"
                  >
                    {isPlaying ? (
                      <Pause className="h-4 w-4" />
                    ) : (
                      <Play className="h-4 w-4" />
                    )}
                  </button>
                  <button
                    type="button"
                    onClick={() => setIsMuted((m) => !m)}
                    aria-label={isMuted ? 'Bật tiếng' : 'Tắt tiếng'}
                    className="flex h-8 w-8 items-center justify-center rounded-full hover:bg-white/15"
                  >
                    {isMuted ? (
                      <VolumeX className="h-4 w-4" />
                    ) : (
                      <Volume2 className="h-4 w-4" />
                    )}
                  </button>
                  <span className="font-mono tabular-nums">
                    {formatSeconds(elapsed)} / {video.duration}
                  </span>
                </div>
                <span className="text-white/75">Phát mô phỏng an toàn</span>
              </div>
            </div>
          </div>

          {/* Title & Metadata */}
          <div className="px-4 pt-4 lg:px-0">
            <h1 className="font-display text-lg font-bold leading-snug text-[#0F0F10] dark:text-[#F5F5F7] sm:text-xl">
              {video.title}
            </h1>
            <p className="mt-1.5 text-sm text-zinc-600 dark:text-zinc-400">
              <span className="tabular-nums">{formatViews(video.views)}</span>
              <span className="mx-1.5">·</span>
              <span>{video.uploadDate}</span>
              <span className="mx-1.5">·</span>
              <span>{video.category}</span>
            </p>

            {/* Channel & Subscribe Row */}
            <div className="mt-4 flex flex-wrap items-center justify-between gap-4 border-y border-zinc-200 py-3.5 dark:border-zinc-800">
              {channel && (
                <div className="flex min-w-0 items-center gap-3">
                  <div
                    className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-sm font-bold text-white"
                    style={{ backgroundColor: channel.color }}
                  >
                    {getInitials(channel.name)}
                  </div>
                  <div className="min-w-0">
                    <p className="truncate text-sm font-bold">{channel.name}</p>
                    <p className="text-xs tabular-nums text-zinc-600 dark:text-zinc-400">
                      {formatSubscribers(effectiveSubscriberCount)}
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={onToggleSubscribe}
                    className={`ml-2 min-h-[40px] shrink-0 whitespace-nowrap rounded-xl px-4 py-2 text-sm font-semibold transition-colors ${
                      isSubscribed
                        ? 'bg-zinc-200 text-zinc-900 hover:bg-zinc-300 dark:bg-zinc-800 dark:text-zinc-100 dark:hover:bg-zinc-700'
                        : 'bg-[#E52D27] text-white hover:bg-[#C8201B]'
                    }`}
                  >
                    {isSubscribed ? 'Đã đăng ký' : 'Đăng ký'}
                  </button>
                </div>
              )}

              {/* Actions */}
              <div className="no-scrollbar flex items-center gap-2 overflow-x-auto pb-0.5">
                <button
                  type="button"
                  onClick={onToggleLike}
                  className={`flex min-h-[40px] shrink-0 items-center gap-2 whitespace-nowrap rounded-xl px-3.5 text-sm font-medium transition-colors ${
                    isLiked
                      ? 'bg-[#FDE8E7] text-[#E52D27] dark:bg-[#421514] dark:text-[#FF8A85]'
                      : 'bg-zinc-100 text-zinc-800 hover:bg-zinc-200 dark:bg-zinc-800 dark:text-zinc-200 dark:hover:bg-zinc-700'
                  }`}
                >
                  <ThumbsUp className={`h-4 w-4 ${isLiked ? 'fill-current' : ''}`} />
                  <span className="tabular-nums">
                    {formatCompactCount(effectiveLikeCount)}
                  </span>
                </button>
                <button
                  type="button"
                  onClick={onToggleDislike}
                  aria-label="Không thích"
                  className={`flex min-h-[40px] shrink-0 items-center gap-1.5 whitespace-nowrap rounded-xl px-3.5 text-sm font-medium transition-colors ${
                    isDisliked
                      ? 'bg-[#FDE8E7] text-[#E52D27] dark:bg-[#421514] dark:text-[#FF8A85]'
                      : 'bg-zinc-100 text-zinc-800 hover:bg-zinc-200 dark:bg-zinc-800 dark:text-zinc-200 dark:hover:bg-zinc-700'
                  }`}
                >
                  <ThumbsDown
                    className={`h-4 w-4 ${isDisliked ? 'fill-current' : ''}`}
                  />
                  <span>Không thích</span>
                </button>
                <button
                  type="button"
                  onClick={onShare}
                  className="flex min-h-[40px] shrink-0 items-center gap-1.5 whitespace-nowrap rounded-xl bg-zinc-100 px-3.5 text-sm font-medium text-zinc-800 transition-colors hover:bg-zinc-200 dark:bg-zinc-800 dark:text-zinc-200 dark:hover:bg-zinc-700"
                >
                  <Share2 className="h-4 w-4" />
                  <span>Chia sẻ</span>
                </button>
                <button
                  type="button"
                  onClick={onToggleSave}
                  className={`flex min-h-[40px] shrink-0 items-center gap-1.5 whitespace-nowrap rounded-xl px-3.5 text-sm font-medium transition-colors ${
                    isSaved
                      ? 'bg-[#FDE8E7] text-[#E52D27] dark:bg-[#421514] dark:text-[#FF8A85]'
                      : 'bg-zinc-100 text-zinc-800 hover:bg-zinc-200 dark:bg-zinc-800 dark:text-zinc-200 dark:hover:bg-zinc-700'
                  }`}
                >
                  <Bookmark className={`h-4 w-4 ${isSaved ? 'fill-current' : ''}`} />
                  <span>{isSaved ? 'Đã lưu' : 'Lưu video'}</span>
                </button>
                <button
                  type="button"
                  onClick={onToggleFavorite}
                  className={`flex min-h-[40px] shrink-0 items-center gap-1.5 whitespace-nowrap rounded-xl px-3.5 text-sm font-medium transition-colors ${
                    isFavorite
                      ? 'bg-[#FDE8E7] text-[#E52D27] dark:bg-[#421514] dark:text-[#FF8A85]'
                      : 'bg-zinc-100 text-zinc-800 hover:bg-zinc-200 dark:bg-zinc-800 dark:text-zinc-200 dark:hover:bg-zinc-700'
                  }`}
                >
                  <Heart className={`h-4 w-4 ${isFavorite ? 'fill-current' : ''}`} />
                  <span>Yêu thích</span>
                </button>
              </div>
            </div>

            {/* Expandable Description */}
            <div
              onClick={() => setDescExpanded((v) => !v)}
              role="button"
              tabIndex={0}
              onKeyDown={(e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                  e.preventDefault();
                  setDescExpanded((v) => !v);
                }
              }}
              className="mt-4 cursor-pointer rounded-2xl bg-zinc-100 p-4 text-sm leading-relaxed text-zinc-800 transition-colors hover:bg-zinc-200/70 dark:bg-[#1A1A1F] dark:text-zinc-200 dark:hover:bg-[#23232A]"
            >
              <p className={descExpanded ? '' : 'line-clamp-2'}>{video.description}</p>
              <span className="mt-2 inline-block text-xs font-semibold text-[#E52D27]">
                {descExpanded ? 'Thu gọn' : 'Xem thêm mô tả'}
              </span>
            </div>

            {/* Comments */}
            <section className="mt-6">
              <h2 className="font-display text-base font-bold">
                Bình luận ({comments.length})
              </h2>
              <form onSubmit={handleSubmit} className="mt-3 flex items-center gap-2">
                <input
                  type="text"
                  value={draft}
                  onChange={(e) => setDraft(e.target.value)}
                  placeholder="Viết bình luận của bạn..."
                  className="min-w-0 flex-1 rounded-xl border border-zinc-200 bg-white px-3.5 py-2.5 text-sm outline-none transition-colors focus:border-[#E52D27] dark:border-zinc-700 dark:bg-[#1A1A1F]"
                />
                <button
                  type="submit"
                  className="flex min-h-[42px] shrink-0 items-center gap-2 whitespace-nowrap rounded-xl bg-[#E52D27] px-4 py-2 text-sm font-semibold text-white transition-colors hover:bg-[#C8201B]"
                >
                  <Send className="h-4 w-4" />
                  Gửi
                </button>
              </form>

              <div className="mt-5 divide-y divide-zinc-200 dark:divide-zinc-800">
                {comments.length === 0 ? (
                  <p className="py-6 text-sm text-zinc-500 dark:text-zinc-400">
                    Chưa có bình luận nào cho video này.
                  </p>
                ) : (
                  comments.map((c) => (
                    <div key={c.id} className="flex gap-3 py-3.5">
                      <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-zinc-200 text-xs font-bold text-zinc-700 dark:bg-zinc-800 dark:text-zinc-200">
                        {getInitials(c.username)}
                      </div>
                      <div className="min-w-0 flex-1">
                        <p className="text-xs text-zinc-500 dark:text-zinc-400">
                          <span className="font-semibold text-[#0F0F10] dark:text-[#F5F5F7]">
                            {c.username}
                          </span>
                          <span className="mx-1.5">·</span>
                          <span>{c.createdAt}</span>
                        </p>
                        <p className="mt-1 text-sm leading-relaxed text-zinc-800 dark:text-zinc-200">
                          {c.content}
                        </p>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </section>
          </div>
        </div>

        {/* Recommended Videos Column */}
        <aside className="px-4 lg:px-0">
          <h2 className="mb-3 font-display text-base font-bold">Video đề xuất</h2>
          <div className="space-y-3">
            {recommended.map((rec) => {
              const recCh = getChannel(rec.channelId);
              return (
                <button
                  key={rec.id}
                  type="button"
                  onClick={() => onSelectVideo(rec.id)}
                  className="group flex w-full gap-3 rounded-xl text-left transition-colors hover:bg-zinc-100/70 dark:hover:bg-[#1A1A1F]"
                >
                  <VideoThumbnail
                    video={rec}
                    className="aspect-video w-40 shrink-0 rounded-xl"
                  />
                  <div className="min-w-0 flex-1 py-0.5">
                    <h3 className="line-clamp-2 text-sm font-semibold leading-snug text-[#0F0F10] dark:text-[#F5F5F7]">
                      {rec.title}
                    </h3>
                    <p className="mt-1 truncate text-xs text-zinc-600 dark:text-zinc-400">
                      {recCh?.name}
                    </p>
                    <p className="mt-0.5 text-xs tabular-nums text-zinc-500 dark:text-zinc-400">
                      {formatViews(rec.views)} · {rec.uploadDate}
                    </p>
                  </div>
                </button>
              );
            })}
          </div>
        </aside>
      </div>
    </div>
  );
}

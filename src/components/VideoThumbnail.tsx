import { useState } from 'react';
import {
  BookOpen,
  Code2,
  Film,
  Gamepad2,
  Laptop,
  Mountain,
  Music2,
  Newspaper,
} from 'lucide-react';
import { Video } from '../types';

interface VideoThumbnailProps {
  video: Video;
  showDuration?: boolean;
  className?: string;
}

function MotifGlyph({ motif }: { motif: Video['motif'] }) {
  const cls = 'w-16 h-16 text-white/15';
  switch (motif) {
    case 'music':
      return <Music2 className={cls} strokeWidth={1.5} />;
    case 'tech':
      return <Code2 className={cls} strokeWidth={1.5} />;
    case 'gaming':
      return <Gamepad2 className={cls} strokeWidth={1.5} />;
    case 'news':
      return <Newspaper className={cls} strokeWidth={1.5} />;
    case 'study':
      return <BookOpen className={cls} strokeWidth={1.5} />;
    case 'travel':
      return <Mountain className={cls} strokeWidth={1.5} />;
    case 'cinema':
      return <Film className={cls} strokeWidth={1.5} />;
    default:
      return <Laptop className={cls} strokeWidth={1.5} />;
  }
}

export function VideoThumbnail({
  video,
  showDuration = true,
  className = '',
}: VideoThumbnailProps) {
  const [imgFailed, setImgFailed] = useState(false);
  const showImage = Boolean(video.thumbnail) && !imgFailed;

  return (
    <div
      className={`relative overflow-hidden select-none ${className}`}
      style={{
        background: `linear-gradient(135deg, ${video.accentFrom} 0%, ${video.accentTo} 100%)`,
      }}
    >
      {showImage ? (
        <img
          src={video.thumbnail}
          alt={video.title}
          referrerPolicy="no-referrer"
          onError={() => setImgFailed(true)}
          className="h-full w-full object-cover transition-transform duration-300 ease-out group-hover:scale-[1.03]"
        />
      ) : (
        <div className="relative flex h-full w-full flex-col justify-between p-4">
          <div className="pointer-events-none absolute -right-4 -top-4 h-28 w-28 rounded-full bg-white/10 blur-2xl" />
          <div className="pointer-events-none absolute right-3 top-3">
            <MotifGlyph motif={video.motif} />
          </div>
          <span className="relative z-10 text-xs font-medium text-white/80">
            {video.category}
          </span>
          <p className="relative z-10 line-clamp-2 max-w-[88%] font-display text-sm font-semibold leading-snug text-white">
            {video.title}
          </p>
        </div>
      )}

      {/* Subtle bottom scrim when image is present for badge legibility */}
      {showImage && showDuration && (
        <div className="pointer-events-none absolute inset-x-0 bottom-0 h-14 bg-gradient-to-t from-black/55 to-transparent" />
      )}

      {showDuration && (
        <span className="absolute bottom-2 right-2 rounded-md bg-black/80 px-1.5 py-0.5 font-mono text-[11px] font-medium tabular-nums text-white">
          {video.duration}
        </span>
      )}
    </div>
  );
}

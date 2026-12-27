"""
Offline 5-split Recommender Evaluation for AniAtlas (FR-17, O7).
Compares AniAtlas TF-IDF Cosine Similarity against Popularity and Uniform Random baselines
on Precision@10, nDCG@10, Catalogue Coverage, and Long-Tail Share.

Usage:
    python tests/recsys-eval/evaluate.py --data ratings.json
    (or run without arguments to execute a smoke check on synthetic demo ratings)
"""
from __future__ import annotations

import argparse
import json
import math
import random
import statistics
from collections import Counter, defaultdict
from pathlib import Path


def build_idf(items: dict[int, dict]) -> dict[str, float]:
    n = len(items)
    df: Counter[str] = Counter()
    for item in items.values():
        feats = {f"G:{g}" for g in item["genres"]} | {f"T:{t}" for t in item["tags"]}
        for f in feats:
            df[f] += 1
    return {f: math.log((n + 1.0) / (cnt + 1.0)) + 1.0 for f, cnt in df.items()}


def item_vector(item: dict, idf: dict[str, float]) -> dict[str, float]:
    vec: dict[str, float] = {}
    for g in item["genres"]:
        k = f"G:{g}"
        vec[k] = 1.0 * idf.get(k, 1.0)
    for t in item["tags"]:
        k = f"T:{t}"
        vec[k] = 1.2 * idf.get(k, 1.0)
    return vec


def cosine(a: dict[str, float], b: dict[str, float]) -> float:
    na = math.sqrt(sum(v * v for v in a.values()))
    nb = math.sqrt(sum(v * v for v in b.values()))
    if na == 0.0 or nb == 0.0:
        return 0.0
    dot = sum(v * b.get(k, 0.0) for k, v in a.items())
    return dot / (na * nb)


def precision_at_k(ranked: list[int], relevant: set[int], k: int = 10) -> float:
    if k <= 0:
        return 0.0
    hits = sum(1 for item_id in ranked[:k] if item_id in relevant)
    return hits / k


def ndcg_at_k(ranked: list[int], relevant: set[int], k: int = 10) -> float:
    dcg = sum(1.0 / math.log2(idx + 2) for idx, iid in enumerate(ranked[:k]) if iid in relevant)
    ideal_hits = min(len(relevant), k)
    if ideal_hits == 0:
        return 0.0
    idcg = sum(1.0 / math.log2(idx + 2) for idx in range(ideal_hits))
    return dcg / idcg


def evaluate(items: dict[int, dict], user_ratings: dict[int, dict[int, int]], splits: int = 5, k: int = 10):
    idf = build_idf(items)
    vectors = {iid: item_vector(meta, idf) for iid, meta in items.items()}
    all_item_ids = list(items.keys())

    # Popularity counts across dataset to define long-tail (bottom 80% of items by rating frequency)
    pop_counts: Counter[int] = Counter()
    for ratings in user_ratings.values():
        for iid in ratings:
            pop_counts[iid] += 1
    sorted_by_pop = sorted(all_item_ids, key=lambda i: pop_counts[i], reverse=True)
    head_cutoff = max(1, int(0.2 * len(sorted_by_pop)))
    long_tail_ids = set(sorted_by_pop[head_cutoff:])

    metrics = {m: defaultdict(list) for m in ("tfidf_cosine", "popularity", "random")}

    for seed in range(splits):
        rng = random.Random(42 + seed)
        split_recs = {m: set() for m in metrics}
        split_tail_hits = {m: 0 for m in metrics}
        split_total_recs = {m: 0 for m in metrics}
        split_p = {m: [] for m in metrics}
        split_ndcg = {m: [] for m in metrics}

        for uid, ratings in user_ratings.items():
            positives = [iid for iid, score in ratings.items() if score >= 7]
            if len(positives) < 5:
                continue
            holdout_size = max(1, round(0.2 * len(positives)))
            holdout = set(rng.sample(positives, holdout_size))
            train_ratings = {iid: s for iid, s in ratings.items() if iid not in holdout}
            candidates = [iid for iid in all_item_ids if iid not in train_ratings]

            # 1. TF-IDF Content-Based
            mean_r = statistics.mean(train_ratings.values()) if len(train_ratings) > 1 else 5.5
            profile: dict[str, float] = defaultdict(float)
            for iid, score in train_ratings.items():
                delta = score - mean_r
                for fk, fv in vectors[iid].items():
                    profile[fk] += delta * fv
            cb_ranked = sorted(
                candidates,
                key=lambda iid: cosine(profile, vectors[iid]) + 0.05 * (items[iid].get("avg_rating", 0.0) / 10.0),
                reverse=True,
            )[:k]

            # 2. Popularity baseline
            pop_ranked = sorted(candidates, key=lambda iid: (pop_counts[iid], items[iid].get("avg_rating", 0.0)), reverse=True)[:k]

            # 3. Random baseline
            rand_ranked = rng.sample(candidates, min(k, len(candidates)))

            for name, ranked in (("tfidf_cosine", cb_ranked), ("popularity", pop_ranked), ("random", rand_ranked)):
                split_p[name].append(precision_at_k(ranked, holdout, k))
                split_ndcg[name].append(ndcg_at_k(ranked, holdout, k))
                split_recs[name].update(ranked)
                split_tail_hits[name] += sum(1 for iid in ranked if iid in long_tail_ids)
                split_total_recs[name] += len(ranked)

        for name in metrics:
            metrics[name]["precision@10"].append(statistics.mean(split_p[name]) if split_p[name] else 0.0)
            metrics[name]["ndcg@10"].append(statistics.mean(split_ndcg[name]) if split_ndcg[name] else 0.0)
            metrics[name]["coverage"].append(len(split_recs[name]) / max(1, len(all_item_ids)))
            metrics[name]["long_tail_share"].append(
                split_tail_hits[name] / max(1, split_total_recs[name])
            )

    print(f"=== AniAtlas Offline Recommender Evaluation ({splits} splits, k={k}) ===")
    for name, m in metrics.items():
        print(f"\nModel: {name}")
        for metric_name, vals in m.items():
            mean_v = statistics.mean(vals)
            std_v = statistics.stdev(vals) if len(vals) > 1 else 0.0
            print(f"  {metric_name:16s}: {mean_v:.4f} +/- {std_v:.4f}")


def build_smoke_dataset():
    rng = random.Random(7)
    genre_pool = ["horror", "comedy", "sci-fi", "fantasy", "drama", "musical", "mystery", "surreal"]
    tag_pool = ["2d", "3d", "dark-comedy", "robots", "hand-drawn", "analog-horror", "no-dialogue", "cyberpunk"]
    items = {}
    for iid in range(1, 61):
        items[iid] = {
            "genres": rng.sample(genre_pool, 2),
            "tags": rng.sample(tag_pool, 2),
            "avg_rating": round(rng.uniform(7.2, 9.4), 2),
        }
    user_ratings = {}
    for uid in range(1, 25):
        fav_g = set(rng.sample(genre_pool, 2))
        rated_ids = rng.sample(list(items.keys()), 18)
        user_ratings[uid] = {
            iid: (rng.randint(8, 10) if fav_g & set(items[iid]["genres"]) else rng.randint(3, 6))
            for iid in rated_ids
        }
    return items, user_ratings


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--data", type=Path, default=None, help="Path to JSON dataset with items & user_ratings")
    args = parser.parse_args()
    if args.data and args.data.exists():
        raw = json.loads(args.data.read_text(encoding="utf-8"))
        items = {int(k): v for k, v in raw["items"].items()}
        ratings = {int(u): {int(i): int(s) for i, s in r.items()} for u, r in raw["user_ratings"].items()}
    else:
        items, ratings = build_smoke_dataset()
    evaluate(items, ratings)

(ns clojurelings.manifest
  (:require [babashka.fs :as fs]
            [clojure.edn :as edn]))

(defn- enrich-exercise
  [idx ex]
  (let [{:keys [name dir]} ex
        rel (str dir "/" name ".clj")]
    (merge {:test true
            :run-main false
            :min-assertions 1}
           ex
           {:index idx
            :rel-path rel
            :path (str "exercises/" rel)
            :solution-path (str "solutions/" rel)
            :template-exercise (str "resources/clojurelings/exercises/" rel)
            :template-solution (str "resources/clojurelings/solutions/" rel)})))

(defn load-exercises
  ([] (load-exercises "."))
  ([root]
   (let [manifest-file (fs/file root "exercises.edn")]
     (when-not (fs/exists? manifest-file)
       (throw (ex-info (str "Manifest not found: " manifest-file)
                       {:path (str manifest-file)})))
     (let [data (edn/read-string (slurp manifest-file))
           raw (if (map? data) (:exercises data) data)]
       (vec (map-indexed enrich-exercise raw))))))

(defn find-exercise
  "Find an exercise by exact name, 1-based index string, or relative path suffix."
  [exercises query]
  (when (some? query)
    (let [q (str query)]
      (or (first (filter #(= q (:name %)) exercises))
          (when (re-matches #"\d+" q)
            (let [idx (dec (parse-long q))]
              (when (and (>= idx 0) (< idx (count exercises)))
                (nth exercises idx))))
          (first (filter #(= q (:path %)) exercises))
          (first (filter #(= q (:rel-path %)) exercises))))))

(defn exercise-names
  [exercises]
  (mapv :name exercises))

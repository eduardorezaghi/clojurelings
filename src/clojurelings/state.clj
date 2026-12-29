(ns clojurelings.state
  (:require [babashka.fs :as fs]
            [clojure.string :as str]))

(def state-filename ".clojurelings-state.txt")

(def ^:private header-comment "# DON'T EDIT THIS FILE!")

(defn state-file
  [root]
  (fs/file root state-filename))

(defn next-pending
  "Return the next pending exercise after `current-name` (wrapping around),
   or nil if every exercise is done."
  [exercises {:keys [current done]}]
  (let [n (count exercises)
        start-idx (or (first (keep-indexed (fn [i ex] (when (= (:name ex) current) i))
                                           exercises))
                      0)]
    (when (pos? n)
      (first
       (for [offset (range 1 (inc n))
             :let [ex (nth exercises (mod (+ start-idx offset) n))]
             :when (not (contains? done (:name ex)))]
         ex)))))

(defn first-pending
  [exercises done]
  (first (remove #(contains? done (:name %)) exercises)))

(defn default-state
  [exercises]
  {:current (:name (first exercises))
   :done #{}})

(defn read-state
  [root exercises]
  (let [f (state-file root)
        valid-names (set (map :name exercises))]
    (if-not (fs/exists? f)
      (default-state exercises)
      (let [lines (->> (str/split-lines (slurp f))
                       (map str/trim)
                       (remove #(or (str/blank? %) (str/starts-with? % "#"))))
            cur (first lines)
            done (->> (rest lines)
                      (filter valid-names)
                      set)
            resolved-cur (if (valid-names cur)
                           cur
                           (or (:name (first-pending exercises done))
                               (:name (first exercises))))]
        {:current resolved-cur
         :done done}))))

(defn write-state!
  [root {:keys [current done]}]
  (let [f (state-file root)
        done-lines (sort done)
        content (str header-comment "\n\n"
                     (or current "") "\n\n"
                     (str/join "\n" done-lines)
                     (when (seq done-lines) "\n"))]
    (spit f content)))

(defn mark-done
  [state ex-name]
  (update state :done (fnil conj #{}) ex-name))

(defn mark-pending
  [state ex-name]
  (update state :done (fnil disj #{}) ex-name))

(defn set-current
  [state ex-name]
  (assoc state :current ex-name))

(defn all-done?
  [exercises {:keys [done]}]
  (every? #(contains? done (:name %)) exercises))

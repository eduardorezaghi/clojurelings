(ns clojurelings.threading1
  (:require [clojure.test :refer [deftest is]]))

(defn upgrade-account [account]
  (-> account
      (assoc :tier :pro)
      (update :credits + 100)
      (dissoc :trial-ends)))

(deftest thread-first-test
  (is (= {:id 1 :tier :pro :credits 150}
         (upgrade-account {:id 1 :tier :free :credits 50 :trial-ends "2026-01-01"}))))
